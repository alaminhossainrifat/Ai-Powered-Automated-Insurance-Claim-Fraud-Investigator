import { Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { tap } from 'rxjs/operators';
import { Observable } from 'rxjs';
import { User } from '../models/user.model';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class AuthService {
    private apiUrl = environment.apiUrl;
    private currentUser = signal<User | null>(null);

    constructor(private http: HttpClient) {
        const stored = localStorage.getItem('user');
        if (stored) this.currentUser.set(JSON.parse(stored));
    }

    register(name: string, email: string, password: string): Observable<any> {
        return this.http.post<any>(`${this.apiUrl}/auth/register`, { name, email, password });
    }

    login(email: string, password: string): Observable<any> {
        return this.http.post<any>(`${this.apiUrl}/auth/login`, { email, password })
            .pipe(tap(response => {
                const user: User = response.data;
                localStorage.setItem('user', JSON.stringify(user));
                this.currentUser.set(user);
            }));
    }

    logout(): void {
        localStorage.removeItem('user');
        this.currentUser.set(null);
    }

    getToken(): string | null {
        return this.currentUser()?.token ?? null;
    }

    isLoggedIn(): boolean {
        return !!this.currentUser();
    }

    getRole(): string | null {
        return this.currentUser()?.role ?? null;
    }

    isAdmin(): boolean {
        const role = this.getRole();
        return role === 'ADMIN' || role === 'INVESTIGATOR';
    }
}