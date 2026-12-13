import axios, { AxiosError } from 'axios';

export const TOKEN_KEY = 'reclaim-token';

export const api = axios.create({
    baseURL: import.meta.env.VITE_API_URL,
});

api.interceptors.request.use((config) => {
    const token = localStorage.getItem(TOKEN_KEY);
    if (token) {
        config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
});

// Matches Spring Data's PagedModel
export interface Page<T> {
    content: T[];
    page: {
        size: number;
        number: number;
        totalElements: number;
        totalPages: number;
    };
}

export interface Category {
    id: number;
    name: string;
}

export interface Location {
    id: number;
    name: string;
}

export type ItemStatus = 'IN_STORAGE' | 'RETURNED';

export interface FoundItem {
    id: number;
    description: string;
    dateFound: string;
    status: ItemStatus;
    category: Category;
    foundLocation: Location;
    storageLocation: Location;
    createdAt: string;
}

export type InquiryStatus = 'OPEN' | 'CLOSED';

export interface Inquiry {
    id: number;
    itemDescription: string;
    dateLost: string | null;
    claimantName: string;
    claimantContact: string;
    notes: string | null;
    status: InquiryStatus;
    candidate: FoundItem | null;
    createdAt: string;
}

export interface ReturnRecord {
    id: number;
    itemId: number;
    itemDescription: string;
    inquiryId: number;
    claimantName: string;
    completedBy: string;
    verificationNotes: string;
    returnedAt: string;
}

export function errorMessage(error: unknown) {
    if (error instanceof AxiosError && typeof error.response?.data?.detail === 'string') {
        return error.response.data.detail;
    }
    return 'Something went wrong!';
}
