import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Policy, PolicyPage, PolicySummary } from '../models/policy.model';
@Injectable({ providedIn: 'root' })
export class PolicyService {
 private http = inject(HttpClient); private base = '/api/v1/policies';
 list(filters: {search?: string; status?: string; lineOfBusiness?: string; page: number; size: number; sortBy: string; sortDirection: string}): Observable<PolicyPage> {
  let params = new HttpParams().set('page', filters.page).set('size', filters.size).set('sortBy', filters.sortBy).set('sortDirection', filters.sortDirection);
  if (filters.search) params = params.set('search', filters.search);
  if (filters.status) params = params.set('status', filters.status);
  if (filters.lineOfBusiness) params = params.set('lineOfBusiness', filters.lineOfBusiness);
  return this.http.get<PolicyPage>(this.base, { params });
 }
 summary(): Observable<PolicySummary> { return this.http.get<PolicySummary>(`${this.base}/summary`); }
 flag(policyIds: string[]): Observable<{flaggedCount: number; message: string}> { return this.http.patch<{flaggedCount: number; message: string}>(`${this.base}/flag`, {policyIds}); }
 get(id: string): Observable<Policy> { return this.http.get<Policy>(`${this.base}/${id}`); }
}
