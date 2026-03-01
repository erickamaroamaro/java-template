import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import SharedModule from 'app/shared/shared.module';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';
import { ITransactionRecord } from '../transaction-record.model';
import { TransactionRecordService } from '../service/transaction-record.service';

@Component({
  templateUrl: './transaction-record-delete-dialog.component.html',
  imports: [SharedModule, FormsModule],
})
export class TransactionRecordDeleteDialogComponent {
  transactionRecord?: ITransactionRecord;

  protected transactionRecordService = inject(TransactionRecordService);
  protected activeModal = inject(NgbActiveModal);

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.transactionRecordService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
