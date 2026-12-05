package lakehouse

import org.apache.spark.sql.expressions.Window
import org.apache.spark.sql.functions._
import org.apache.spark.sql.{DataFrame, SparkSession}

/** Dédoublonnage des clients de la zone brute : normalisation puis conservation de la version la plus récente. */
object DedoublonnageClients {

  def normaliser(clients: DataFrame): DataFrame =
    clients
      .withColumn("id_client", upper(trim(col("id_client"))))
      .withColumn("nom", initcap(lower(trim(regexp_replace(col("nom"), "\\s+", " ")))))
      .withColumn("email", lower(trim(col("email"))))

  def dedoublonner(clients: DataFrame): DataFrame = {
    val plusRecent = Window.partitionBy("id_client").orderBy(col("date_maj").desc, col("email"))
    normaliser(clients)
      .withColumn("rang", row_number().over(plusRecent))
      .where(col("rang") === 1)
      .drop("rang")
  }

  def main(args: Array[String]): Unit = {
    val Array(entree, sortie) = args
    val spark = SparkSession.builder().appName("dedoublonnage-clients").getOrCreate()
    dedoublonner(spark.read.parquet(entree)).write.mode("overwrite").parquet(sortie)
    spark.stop()
  }
}
