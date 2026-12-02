export interface ApiResponse<T> {
	success: boolean;
	timestamp: string;
	status: number;
	data: T;
}

export interface Pagination<T> {
	data: T[];
	meta: {
		total: number;
		page: number;
		size: number;
		totalPages: number;
	};
}
export type PaginationResponse<T> = ApiResponse<Pagination<T>>;
export type Product = {
	createdAt: string;
	id: string;
	name: string;
	price: number;
	qtyInStock: number;
	updatedAt: string;
};

export type User = {
	id: string;
	name: string;
	email: string;
	image: string | null;
	emailVerified: boolean;
	createdAt: string;
	updatedAt: string;
};
