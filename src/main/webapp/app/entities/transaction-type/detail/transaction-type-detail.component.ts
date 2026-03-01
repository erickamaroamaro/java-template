import { Component, input } from '@angular/core';
import { RouterModule } from '@angular/router';

import SharedModule from 'app/shared/shared.module';
import { ITransactionType } from '../transaction-type.model';

@Component({
  selector: 'jhi-transaction-type-detail',
  templateUrl: './transaction-type-detail.component.html',
  imports: [SharedModule, RouterModule],
})
export class TransactionTypeDetailComponent {
  transactionType = input<ITransactionType | null>(null);

  previousState(): void {
    window.history.back();
  }
}
