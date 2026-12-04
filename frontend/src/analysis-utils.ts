export type Finding = {
  severity: string;
  endpoint: string;
  changeType: string;
  status: string;
};

export type FindingFilters = {
  severity: string;
  endpoint: string;
  changeType: string;
  safeOnly: boolean;
};

export function filterFindings<T extends Finding>(findings: T[], filters: FindingFilters): T[] {
  return findings.filter(finding =>
    (filters.severity === 'ALL' || finding.severity === filters.severity)
    && (filters.endpoint === 'ALL' || finding.endpoint === filters.endpoint)
    && (filters.changeType === 'ALL' || finding.changeType === filters.changeType)
    && (!filters.safeOnly || finding.status === 'AUTO_FIXABLE'));
}
