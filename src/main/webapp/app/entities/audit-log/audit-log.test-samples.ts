import dayjs from 'dayjs/esm';

import { IAuditLog, NewAuditLog } from './audit-log.model';

export const sampleWithRequiredData: IAuditLog = {
  id: 24557,
  action: 'soulful ah',
  timestamp: dayjs('2026-03-01T01:17'),
};

export const sampleWithPartialData: IAuditLog = {
  id: 1162,
  action: 'on',
  details: 'concerning ack',
  ipAddress: 'early queasily emboss',
  timestamp: dayjs('2026-03-01T00:04'),
};

export const sampleWithFullData: IAuditLog = {
  id: 16792,
  action: 'hasty carelessly neighboring',
  details: 'worldly',
  ipAddress: 'pish',
  timestamp: dayjs('2026-03-01T08:03'),
};

export const sampleWithNewData: NewAuditLog = {
  action: 'far apricot',
  timestamp: dayjs('2026-03-01T07:42'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
