import { describe, expect, it } from 'vitest';
import { filterFindings } from './analysis-utils';

const findings = [
  { severity: 'CRITICAL', endpoint: 'POST /users', changeType: 'REQUIRED_FIELD_ADDED', status: 'MANUAL_REVIEW_REQUIRED' },
  { severity: 'HIGH', endpoint: 'POST /users', changeType: 'FIELD_RENAMED', status: 'AUTO_FIXABLE' },
  { severity: 'HIGH', endpoint: 'GET /users', changeType: 'FIELD_REMOVED', status: 'MANUAL_REVIEW_REQUIRED' },
];

describe('analysis finding filters', () => {
  it('combines severity, endpoint, change type, and safe-mapping filters', () => {
    expect(filterFindings(findings, {
      severity: 'HIGH', endpoint: 'POST /users', changeType: 'FIELD_RENAMED', safeOnly: true,
    })).toEqual([findings[1]]);
  });

  it('returns no manual-review finding when safe mappings are selected', () => {
    expect(filterFindings(findings, {
      severity: 'ALL', endpoint: 'ALL', changeType: 'ALL', safeOnly: true,
    })).toEqual([findings[1]]);
  });
});
