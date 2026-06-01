export interface User {
  id: number;
  name: string;
  email: string;
  role: 'ADMIN' | 'INVESTIGATOR' | 'USER';
  token?: string;
}