import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { ITransactionRecord, NewTransactionRecord } from '../transaction-record.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts ITransactionRecord for edit and NewTransactionRecordFormGroupInput for create.
 */
type TransactionRecordFormGroupInput = ITransactionRecord | PartialWithRequiredKeyOf<NewTransactionRecord>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends ITransactionRecord | NewTransactionRecord> = Omit<T, 'timestamp'> & {
  timestamp?: string | null;
};

type TransactionRecordFormRawValue = FormValueOf<ITransactionRecord>;

type NewTransactionRecordFormRawValue = FormValueOf<NewTransactionRecord>;

type TransactionRecordFormDefaults = Pick<NewTransactionRecord, 'id' | 'timestamp'>;

type TransactionRecordFormGroupContent = {
  id: FormControl<TransactionRecordFormRawValue['id'] | NewTransactionRecord['id']>;
  transactionId: FormControl<TransactionRecordFormRawValue['transactionId']>;
  amount: FormControl<TransactionRecordFormRawValue['amount']>;
  description: FormControl<TransactionRecordFormRawValue['description']>;
  status: FormControl<TransactionRecordFormRawValue['status']>;
  timestamp: FormControl<TransactionRecordFormRawValue['timestamp']>;
  wallet: FormControl<TransactionRecordFormRawValue['wallet']>;
  type: FormControl<TransactionRecordFormRawValue['type']>;
};

export type TransactionRecordFormGroup = FormGroup<TransactionRecordFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class TransactionRecordFormService {
  createTransactionRecordFormGroup(transactionRecord: TransactionRecordFormGroupInput = { id: null }): TransactionRecordFormGroup {
    const transactionRecordRawValue = this.convertTransactionRecordToTransactionRecordRawValue({
      ...this.getFormDefaults(),
      ...transactionRecord,
    });
    return new FormGroup<TransactionRecordFormGroupContent>({
      id: new FormControl(
        { value: transactionRecordRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      transactionId: new FormControl(transactionRecordRawValue.transactionId, {
        validators: [Validators.required],
      }),
      amount: new FormControl(transactionRecordRawValue.amount, {
        validators: [Validators.required],
      }),
      description: new FormControl(transactionRecordRawValue.description),
      status: new FormControl(transactionRecordRawValue.status, {
        validators: [Validators.required],
      }),
      timestamp: new FormControl(transactionRecordRawValue.timestamp, {
        validators: [Validators.required],
      }),
      wallet: new FormControl(transactionRecordRawValue.wallet),
      type: new FormControl(transactionRecordRawValue.type),
    });
  }

  getTransactionRecord(form: TransactionRecordFormGroup): ITransactionRecord | NewTransactionRecord {
    return this.convertTransactionRecordRawValueToTransactionRecord(
      form.getRawValue() as TransactionRecordFormRawValue | NewTransactionRecordFormRawValue,
    );
  }

  resetForm(form: TransactionRecordFormGroup, transactionRecord: TransactionRecordFormGroupInput): void {
    const transactionRecordRawValue = this.convertTransactionRecordToTransactionRecordRawValue({
      ...this.getFormDefaults(),
      ...transactionRecord,
    });
    form.reset(
      {
        ...transactionRecordRawValue,
        id: { value: transactionRecordRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */,
    );
  }

  private getFormDefaults(): TransactionRecordFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      timestamp: currentTime,
    };
  }

  private convertTransactionRecordRawValueToTransactionRecord(
    rawTransactionRecord: TransactionRecordFormRawValue | NewTransactionRecordFormRawValue,
  ): ITransactionRecord | NewTransactionRecord {
    return {
      ...rawTransactionRecord,
      timestamp: dayjs(rawTransactionRecord.timestamp, DATE_TIME_FORMAT),
    };
  }

  private convertTransactionRecordToTransactionRecordRawValue(
    transactionRecord: ITransactionRecord | (Partial<NewTransactionRecord> & TransactionRecordFormDefaults),
  ): TransactionRecordFormRawValue | PartialWithRequiredKeyOf<NewTransactionRecordFormRawValue> {
    return {
      ...transactionRecord,
      timestamp: transactionRecord.timestamp ? transactionRecord.timestamp.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
