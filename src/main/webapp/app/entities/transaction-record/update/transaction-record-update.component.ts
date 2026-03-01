import { Component, OnInit, inject } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import SharedModule from 'app/shared/shared.module';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';

import { IWallet } from 'app/entities/wallet/wallet.model';
import { WalletService } from 'app/entities/wallet/service/wallet.service';
import { ITransactionType } from 'app/entities/transaction-type/transaction-type.model';
import { TransactionTypeService } from 'app/entities/transaction-type/service/transaction-type.service';
import { TransactionStatus } from 'app/entities/enumerations/transaction-status.model';
import { TransactionRecordService } from '../service/transaction-record.service';
import { ITransactionRecord } from '../transaction-record.model';
import { TransactionRecordFormGroup, TransactionRecordFormService } from './transaction-record-form.service';

@Component({
  selector: 'jhi-transaction-record-update',
  templateUrl: './transaction-record-update.component.html',
  imports: [SharedModule, FormsModule, ReactiveFormsModule],
})
export class TransactionRecordUpdateComponent implements OnInit {
  isSaving = false;
  transactionRecord: ITransactionRecord | null = null;
  transactionStatusValues = Object.keys(TransactionStatus);

  walletsSharedCollection: IWallet[] = [];
  transactionTypesSharedCollection: ITransactionType[] = [];

  protected transactionRecordService = inject(TransactionRecordService);
  protected transactionRecordFormService = inject(TransactionRecordFormService);
  protected walletService = inject(WalletService);
  protected transactionTypeService = inject(TransactionTypeService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: TransactionRecordFormGroup = this.transactionRecordFormService.createTransactionRecordFormGroup();

  compareWallet = (o1: IWallet | null, o2: IWallet | null): boolean => this.walletService.compareWallet(o1, o2);

  compareTransactionType = (o1: ITransactionType | null, o2: ITransactionType | null): boolean =>
    this.transactionTypeService.compareTransactionType(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ transactionRecord }) => {
      this.transactionRecord = transactionRecord;
      if (transactionRecord) {
        this.updateForm(transactionRecord);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const transactionRecord = this.transactionRecordFormService.getTransactionRecord(this.editForm);
    if (transactionRecord.id !== null) {
      this.subscribeToSaveResponse(this.transactionRecordService.update(transactionRecord));
    } else {
      this.subscribeToSaveResponse(this.transactionRecordService.create(transactionRecord));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<ITransactionRecord>>): void {
    result.pipe(finalize(() => this.onSaveFinalize())).subscribe({
      next: () => this.onSaveSuccess(),
      error: () => this.onSaveError(),
    });
  }

  protected onSaveSuccess(): void {
    this.previousState();
  }

  protected onSaveError(): void {
    // Api for inheritance.
  }

  protected onSaveFinalize(): void {
    this.isSaving = false;
  }

  protected updateForm(transactionRecord: ITransactionRecord): void {
    this.transactionRecord = transactionRecord;
    this.transactionRecordFormService.resetForm(this.editForm, transactionRecord);

    this.walletsSharedCollection = this.walletService.addWalletToCollectionIfMissing<IWallet>(
      this.walletsSharedCollection,
      transactionRecord.wallet,
    );
    this.transactionTypesSharedCollection = this.transactionTypeService.addTransactionTypeToCollectionIfMissing<ITransactionType>(
      this.transactionTypesSharedCollection,
      transactionRecord.type,
    );
  }

  protected loadRelationshipsOptions(): void {
    this.walletService
      .query()
      .pipe(map((res: HttpResponse<IWallet[]>) => res.body ?? []))
      .pipe(
        map((wallets: IWallet[]) => this.walletService.addWalletToCollectionIfMissing<IWallet>(wallets, this.transactionRecord?.wallet)),
      )
      .subscribe((wallets: IWallet[]) => (this.walletsSharedCollection = wallets));

    this.transactionTypeService
      .query()
      .pipe(map((res: HttpResponse<ITransactionType[]>) => res.body ?? []))
      .pipe(
        map((transactionTypes: ITransactionType[]) =>
          this.transactionTypeService.addTransactionTypeToCollectionIfMissing<ITransactionType>(
            transactionTypes,
            this.transactionRecord?.type,
          ),
        ),
      )
      .subscribe((transactionTypes: ITransactionType[]) => (this.transactionTypesSharedCollection = transactionTypes));
  }
}
