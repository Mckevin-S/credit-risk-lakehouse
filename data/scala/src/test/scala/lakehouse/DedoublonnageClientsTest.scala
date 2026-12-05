package lakehouse

import org.apache.spark.sql.SparkSession
import org.scalatest.funsuite.AnyFunSuite

import java.sql.Date

class DedoublonnageClientsTest extends AnyFunSuite {

  private lazy val spark = SparkSession.builder().master("local[1]").appName("tests")
    .config("spark.ui.enabled", "false").getOrCreate()

  test("une ligne par client, la plus récente, nom et e-mail normalisés") {
    import spark.implicits._
    val brut = Seq(
      ("C0001", "Client 0001", "client1@exemple.fr", "PARTICULIER", Date.valueOf("2027-01-01")),
      (" c0001", "  CLIENT   0001 ", "CLIENT1@EXEMPLE.FR", "PATRIMONIAL", Date.valueOf("2027-02-01")),
      ("C0002", "awa diallo", "Awa@Exemple.fr", "PROFESSIONNEL", Date.valueOf("2027-01-15"))
    ).toDF("id_client", "nom", "email", "segment", "date_maj")

    val resultat = DedoublonnageClients.dedoublonner(brut).orderBy("id_client").collect()

    assert(resultat.length == 2)
    assert(resultat(0).getAs[String]("segment") == "PATRIMONIAL")
    assert(resultat(0).getAs[String]("nom") == "Client 0001")
    assert(resultat(1).getAs[String]("nom") == "Awa Diallo")
    assert(resultat(1).getAs[String]("email") == "awa@exemple.fr")
  }
}
