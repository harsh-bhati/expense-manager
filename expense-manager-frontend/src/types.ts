export interface Expense {
  id?: number;
  date: string;
  amount: number;
  vendorName: string;
  description: string;
  category: string;
  anomaly: boolean;
}

export interface VendorSpend {
  vendorName: string;
  totalSpend: number;
}

export interface DashboardResponse {
  monthlyTotalsByCategory: Record<string, number>;
  topVendors: VendorSpend[];
  anomalies: Expense[];
}
