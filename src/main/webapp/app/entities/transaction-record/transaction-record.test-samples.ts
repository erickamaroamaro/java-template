import dayjs from 'dayjs/esm';

import { ITransactionRecord, NewTransactionRecord } from './transaction-record.model';

export const sampleWithRequiredData: ITransactionRecord = {
  id: 6002,
  transactionId: 'narrow',
  amount: 7029.05,
  status: 'FAILED',
  timestamp: dayjs('2026-03-01T07:50'),
};

export const sampleWithPartialData: ITransactionRecord = {
  id: 31578,
  transactionId: 'misread that ouch',
  amount: 24636.03,
  description: 'fork yieldingly',
  status: 'CANCELLED',
  timestamp: dayjs('2026-03-01T19:04'),
};

export const sampleWithFullData: ITransactionRecord = {
  id: 14324,
  transactionId: 'mushy',
  amount: 374.95,
  description: 'pro',
  status: 'COMPLETED',
  timestamp: dayjs('2026-03-01T20:01'),
};

export const sampleWithNewData: NewTransactionRecord = {
  transactionId: 'about besides reluctantly',
  amount: 7162.56,
  status: 'FAILED',
  timestamp: dayjs('2026-03-01T06:30'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
