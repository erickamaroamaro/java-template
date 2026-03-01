import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../transaction-record.test-samples';

import { TransactionRecordFormService } from './transaction-record-form.service';

describe('TransactionRecord Form Service', () => {
  let service: TransactionRecordFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(TransactionRecordFormService);
  });

  describe('Service methods', () => {
    describe('createTransactionRecordFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createTransactionRecordFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            transactionId: expect.any(Object),
            amount: expect.any(Object),
            description: expect.any(Object),
            status: expect.any(Object),
            timestamp: expect.any(Object),
            wallet: expect.any(Object),
            type: expect.any(Object),
          }),
        );
      });

      it('passing ITransactionRecord should create a new form with FormGroup', () => {
        const formGroup = service.createTransactionRecordFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            transactionId: expect.any(Object),
            amount: expect.any(Object),
            description: expect.any(Object),
            status: expect.any(Object),
            timestamp: expect.any(Object),
            wallet: expect.any(Object),
            type: expect.any(Object),
          }),
        );
      });
    });

    describe('getTransactionRecord', () => {
      it('should return NewTransactionRecord for default TransactionRecord initial value', () => {
        const formGroup = service.createTransactionRecordFormGroup(sampleWithNewData);

        const transactionRecord = service.getTransactionRecord(formGroup) as any;

        expect(transactionRecord).toMatchObject(sampleWithNewData);
      });

      it('should return NewTransactionRecord for empty TransactionRecord initial value', () => {
        const formGroup = service.createTransactionRecordFormGroup();

        const transactionRecord = service.getTransactionRecord(formGroup) as any;

        expect(transactionRecord).toMatchObject({});
      });

      it('should return ITransactionRecord', () => {
        const formGroup = service.createTransactionRecordFormGroup(sampleWithRequiredData);

        const transactionRecord = service.getTransactionRecord(formGroup) as any;

        expect(transactionRecord).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing ITransactionRecord should not enable id FormControl', () => {
        const formGroup = service.createTransactionRecordFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewTransactionRecord should disable id FormControl', () => {
        const formGroup = service.createTransactionRecordFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
