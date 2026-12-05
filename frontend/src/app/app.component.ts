import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { ToastModule } from 'primeng/toast';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, ToastModule],
  template: `
    <header class="flex align-items-center gap-3 px-4 py-3 bandeau">
      <i class="pi pi-chart-line text-2xl"></i>
      <div>
        <h1 class="m-0 text-xl">Credit Risk Lakehouse</h1>
        <small>Octroi de crédit et suivi du risque – banque de détail</small>
      </div>
    </header>
    <main class="p-4"><router-outlet /></main>
    <p-toast />
  `,
  styles: [`.bandeau { background: #1f4e79; color: #fff; }`],
})
export class AppComponent {}
