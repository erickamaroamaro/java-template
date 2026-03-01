import { ITransactionType, NewTransactionType } from './transaction-type.model';

export const sampleWithRequiredData: ITransactionType = {
  id: 26122,
  name: 'drat phooey along',
  code: 'some',
};

export const sampleWithPartialData: ITransactionType = {
  id: 32147,
  name: 'pocket-watch',
  code: 'arrogantly trick refer',
};

export const sampleWithFullData: ITransactionType = {
  id: 14350,
  name: 'openly',
  code: 'yahoo',
};

export const sampleWithNewData: NewTransactionType = {
  name: 'blah',
  code: 'forearm',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
