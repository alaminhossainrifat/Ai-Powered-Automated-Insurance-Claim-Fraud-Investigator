import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Claim, ClaimStatus, CreateClaimRequest } from '../models/claim.model';
import { FraudReport } from '../models/fraud-report.model';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class ClaimService {
    private apiUrl = `${environment.apiUrl}/claims`;

    constructor(private http: HttpClient) { }

    createClaim(data: CreateClaimRequest): Observable<any> {
        return this.http.post<any>(this.apiUrl, data);
    }

    getMyClaims(): Observable<any> {
        return this.http.get<any>(`${this.apiUrl}/my-claims`);
    }

    getAllClaims(): Observable<any> {
        return this.http.get<any>(this.apiUrl);
    }

    getClaimById(id: number): Observable<any> {
        return this.http.get<any>(`${this.apiUrl}/${id}`);
    }

    updateStatus(id: number, status: ClaimStatus): Observable<any> {
        return this.http.patch<any>(`${this.apiUrl}/${id}/status`, { status });
    }

    validateClaim(id: number): Observable<any> {
        return this.http.post<any>(`${this.apiUrl}/${id}/validate`, {});
    }

    analyzeClaim(id: number): Observable<any> {
        return this.http.post<any>(`${this.apiUrl}/${id}/analyze`, {});
    }

    getFraudReport(id: number): Observable<any> {
        return this.http.get<any>(`${this.apiUrl}/${id}/report`);
    }
}