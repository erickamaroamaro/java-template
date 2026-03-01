import { Component, input } from '@angular/core';
import { RouterModule } from '@angular/router';

import SharedModule from 'app/shared/shared.module';
import { FormatMediumDatetimePipe } from 'app/shared/date';
import { ITransactionRecord } from '../transaction-record.model';

@Component({
  selector: 'jhi-transaction-record-detail',
  templateUrl: './transaction-record-detail.component.html',
  imports: [SharedModule, RouterModule, FormatMediumDatetimePipe],
})
export class TransactionRecordDetailComponent {
  transactionRecord = input<ITransactionRecord | null>(null);

  previousState(): void {
    window.history.back();
  }
}
