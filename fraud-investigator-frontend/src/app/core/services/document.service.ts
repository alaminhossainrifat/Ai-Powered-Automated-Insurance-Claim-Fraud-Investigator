import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { DocumentType } from '../models/document.model';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class DocumentService {
    private apiUrl = `${environment.apiUrl}/claims`;

    constructor(private http: HttpClient) { }

    uploadDocument(claimId: number, file: File, type: DocumentType): Observable<any> {
        const formData = new FormData();
        formData.append('file', file);
        formData.append('documentType', type);
        return this.http.post<any>(`${this.apiUrl}/${claimId}/documents/upload`, formData);
    }

    extractText(claimId: number, docId: number): Observable<any> {
        return this.http.post<any>(`${this.apiUrl}/${claimId}/documents/${docId}/extract-text`, {});
    }

    getDocuments(claimId: number): Observable<any> {
        return this.http.get<any>(`${this.apiUrl}/${claimId}/documents`);
    }
}