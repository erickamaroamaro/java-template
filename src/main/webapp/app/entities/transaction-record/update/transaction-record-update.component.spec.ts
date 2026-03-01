import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse, provideHttpClient } from '@angular/common/http';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { Subject, from, of } from 'rxjs';

import { IWallet } from 'app/entities/wallet/wallet.model';
import { WalletService } from 'app/entities/wallet/service/wallet.service';
import { ITransactionType } from 'app/entities/transaction-type/transaction-type.model';
import { TransactionTypeService } from 'app/entities/transaction-type/service/transaction-type.service';
import { ITransactionRecord } from '../transaction-record.model';
import { TransactionRecordService } from '../service/transaction-record.service';
import { TransactionRecordFormService } from './transaction-record-form.service';

import { TransactionRecordUpdateComponent } from './transaction-record-update.component';

describe('TransactionRecord Management Update Component', () => {
  let comp: TransactionRecordUpdateComponent;
  let fixture: ComponentFixture<TransactionRecordUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let transactionRecordFormService: TransactionRecordFormService;
  let transactionRecordService: TransactionRecordService;
  let walletService: WalletService;
  let transactionTypeService: TransactionTypeService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [TransactionRecordUpdateComponent],
      providers: [
        provideHttpClient(),
        FormBuilder,
        {
          provide: ActivatedRoute,
          useValue: {
            params: from([{}]),
          },
        },
      ],
    })
      .overrideTemplate(TransactionRecordUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(TransactionRecordUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    transactionRecordFormService = TestBed.inject(TransactionRecordFormService);
    transactionRecordService = TestBed.inject(TransactionRecordService);
    walletService = TestBed.inject(WalletService);
    transactionTypeService = TestBed.inject(TransactionTypeService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call Wallet query and add missing value', () => {
      const transactionRecord: ITransactionRecord = { id: 16157 };
      const wallet: IWallet = { id: 15861 };
      transactionRecord.wallet = wallet;

      const walletCollection: IWallet[] = [{ id: 15861 }];
      jest.spyOn(walletService, 'query').mockReturnValue(of(new HttpResponse({ body: walletCollection })));
      const additionalWallets = [wallet];
      const expectedCollection: IWallet[] = [...additionalWallets, ...walletCollection];
      jest.spyOn(walletService, 'addWalletToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ transactionRecord });
      comp.ngOnInit();

      expect(walletService.query).toHaveBeenCalled();
      expect(walletService.addWalletToCollectionIfMissing).toHaveBeenCalledWith(
        walletCollection,
        ...additionalWallets.map(expect.objectContaining),
      );
      expect(comp.walletsSharedCollection).toEqual(expectedCollection);
    });

    it('should call TransactionType query and add missing value', () => {
      const transactionRecord: ITransactionRecord = { id: 16157 };
      const type: ITransactionType = { id: 4045 };
      transactionRecord.type = type;

      const transactionTypeCollection: ITransactionType[] = [{ id: 4045 }];
      jest.spyOn(transactionTypeService, 'query').mockReturnValue(of(new HttpResponse({ body: transactionTypeCollection })));
      const additionalTransactionTypes = [type];
      const expectedCollection: ITransactionType[] = [...additionalTransactionTypes, ...transactionTypeCollection];
      jest.spyOn(transactionTypeService, 'addTransactionTypeToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ transactionRecord });
      comp.ngOnInit();

      expect(transactionTypeService.query).toHaveBeenCalled();
      expect(transactionTypeService.addTransactionTypeToCollectionIfMissing).toHaveBeenCalledWith(
        transactionTypeCollection,
        ...additionalTransactionTypes.map(expect.objectContaining),
      );
      expect(comp.transactionTypesSharedCollection).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const transactionRecord: ITransactionRecord = { id: 16157 };
      const wallet: IWallet = { id: 15861 };
      transactionRecord.wallet = wallet;
      const type: ITransactionType = { id: 4045 };
      transactionRecord.type = type;

      activatedRoute.data = of({ transactionRecord });
      comp.ngOnInit();

      expect(comp.walletsSharedCollection).toContainEqual(wallet);
      expect(comp.transactionTypesSharedCollection).toContainEqual(type);
      expect(comp.transactionRecord).toEqual(transactionRecord);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ITransactionRecord>>();
      const transactionRecord = { id: 14886 };
      jest.spyOn(transactionRecordFormService, 'getTransactionRecord').mockReturnValue(transactionRecord);
      jest.spyOn(transactionRecordService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ transactionRecord });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: transactionRecord }));
      saveSubject.complete();

      // THEN
      expect(transactionRecordFormService.getTransactionRecord).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(transactionRecordService.update).toHaveBeenCalledWith(expect.objectContaining(transactionRecord));
      expect(comp.isSaving).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ITransactionRecord>>();
      const transactionRecord = { id: 14886 };
      jest.spyOn(transactionRecordFormService, 'getTransactionRecord').mockReturnValue({ id: null });
      jest.spyOn(transactionRecordService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ transactionRecord: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: transactionRecord }));
      saveSubject.complete();

      // THEN
      expect(transactionRecordFormService.getTransactionRecord).toHaveBeenCalled();
      expect(transactionRecordService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ITransactionRecord>>();
      const transactionRecord = { id: 14886 };
      jest.spyOn(transactionRecordService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ transactionRecord });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(transactionRecordService.update).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareWallet', () => {
      it('should forward to walletService', () => {
        const entity = { id: 15861 };
        const entity2 = { id: 8975 };
        jest.spyOn(walletService, 'compareWallet');
        comp.compareWallet(entity, entity2);
        expect(walletService.compareWallet).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareTransactionType', () => {
      it('should forward to transactionTypeService', () => {
        const entity = { id: 4045 };
        const entity2 = { id: 32159 };
        jest.spyOn(transactionTypeService, 'compareTransactionType');
        comp.compareTransactionType(entity, entity2);
        expect(transactionTypeService.compareTransactionType).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
