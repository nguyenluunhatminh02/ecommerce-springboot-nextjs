'use client';

import { useEffect, useState, useCallback } from 'react';
import Link from 'next/link';
import { ShoppingBag, Search, Clock, CheckCircle, Package, Truck, XCircle, Eye } from 'lucide-react';
import apiClient from '@/lib/api-client';
import { formatCurrency, getImageUrl } from '@/lib/utils';
import Badge from '@/components/ui/Badge';
import Pagination from '@/components/ui/Pagination';
import { Skeleton } from '@/components/ui/Skeleton';
import toast from 'react-hot-toast';

interface OrderItem {
  id: string;
  productId: string;
  productName: string;
  productImage: string | null;
  quantity: number;
  price: number;
  subtotal: number;
}

interface Order {
  id: string;
  orderNumber: string;
  status: string;
  paymentStatus: string;
  paymentMethod: string;
  totalAmount: number;
  shippingFee: number;
  items: OrderItem[];
  shippingAddress: {
    fullName: string;
    phone: string;
    addressLine1: string;
    city: string;
    province: string;
  };
  createdAt: string;
}

const statusConfig: Record<string, { label: string; variant: 'success' | 'warning' | 'error' | 'info' | 'default' }> = {
  PENDING: { label: 'Chờ xác nhận', variant: 'warning' },
  CONFIRMED: { label: 'Đã xác nhận', variant: 'info' },
  PROCESSING: { label: 'Đang xử lý', variant: 'info' },
  SHIPPED: { label: 'Đã bàn giao vận chuyển', variant: 'default' },
  IN_TRANSIT: { label: 'Đang vận chuyển', variant: 'default' },
  OUT_FOR_DELIVERY: { label: 'Đang giao tới khách', variant: 'default' },
  DELIVERED: { label: 'Đã giao', variant: 'success' },
  CANCELLED: { label: 'Đã hủy', variant: 'error' },
};

const NEXT_STATUS_MAP: Record<string, { label: string; value: string; color: string }[]> = {
  PENDING: [
    { label: 'Xác nhận đơn', value: 'CONFIRMED', color: 'bg-blue-600 hover:bg-blue-700 text-white' },
    { label: 'Hủy đơn', value: 'CANCELLED', color: 'bg-red-50 hover:bg-red-100 text-red-700' },
  ],
  CONFIRMED: [
    { label: 'Bắt đầu xử lý', value: 'PROCESSING', color: 'bg-blue-600 hover:bg-blue-700 text-white' },
    { label: 'Hủy đơn', value: 'CANCELLED', color: 'bg-red-50 hover:bg-red-100 text-red-700' },
  ],
  PROCESSING: [
    { label: 'Bàn giao vận chuyển', value: 'SHIPPED', color: 'bg-blue-600 hover:bg-blue-700 text-white' },
    { label: 'Hủy đơn', value: 'CANCELLED', color: 'bg-red-50 hover:bg-red-100 text-red-700' },
  ],
  SHIPPED: [
    { label: 'Đang vận chuyển', value: 'IN_TRANSIT', color: 'bg-blue-600 hover:bg-blue-700 text-white' },
  ],
  IN_TRANSIT: [
    { label: 'Đang giao tới khách', value: 'OUT_FOR_DELIVERY', color: 'bg-blue-600 hover:bg-blue-700 text-white' },
  ],
  OUT_FOR_DELIVERY: [
    { label: 'Đã giao thành công', value: 'DELIVERED', color: 'bg-green-600 hover:bg-green-700 text-white' },
  ],
};

export default function SellerOrdersPage() {
  const [orders, setOrders] = useState<Order[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [statusFilter, setStatusFilter] = useState('');
  const [shopId, setShopId] = useState<string | null>(null);
  const [confirmDialog, setConfirmDialog] = useState<{
    open: boolean; orderId?: string; orderNumber?: string; newStatus?: string; label?: string;
  }>({ open: false });
  const [updating, setUpdating] = useState(false);

  useEffect(() => {
    const fetchShop = async () => {
      try {
        const res = await apiClient.get('/shops/my-shop');
        setShopId(res.data.data.id);
      } catch (err) {
        console.error('Failed to fetch shop:', err);
      }
    };
    fetchShop();
  }, []);

  const fetchOrders = useCallback(async () => {
    if (!shopId) return;
    try {
      setIsLoading(true);
      const params = new URLSearchParams({
        page: page.toString(),
        size: '10',
      });
      if (statusFilter) params.set('status', statusFilter);
      const res = await apiClient.get(`/orders/shop/${shopId}?${params}`);
      const data = res.data.data;
      setOrders(data.content || []);
      setTotalPages(data.totalPages || 0);
      setTotalElements(data.totalElements || 0);
    } catch (err) {
      console.error('Failed to fetch orders:', err);
    } finally {
      setIsLoading(false);
    }
  }, [shopId, page, statusFilter]);

  useEffect(() => {
    fetchOrders();
  }, [fetchOrders]);

  const handleUpdateStatus = async () => {
    if (!confirmDialog.orderId || !confirmDialog.newStatus) return;
    setUpdating(true);
    try {
      await apiClient.put(`/orders/${confirmDialog.orderId}/status?status=${confirmDialog.newStatus}`);
      toast.success('Cập nhật trạng thái đơn hàng thành công!');
      setConfirmDialog({ open: false });
      fetchOrders();
    } catch (err) {
      console.error('Failed to update order status:', err);
      toast.error('Không thể cập nhật trạng thái đơn hàng');
    } finally {
      setUpdating(false);
    }
  };

  const formatDate = (dateStr: string) => {
    return new Date(dateStr).toLocaleDateString('vi-VN', {
      day: '2-digit',
      month: '2-digit',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    });
  };

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold">Đơn hàng</h1>
        <p className="text-muted-foreground">{totalElements} đơn hàng</p>
      </div>

      {/* Status Filter */}
      <div className="flex flex-wrap gap-2">
        <button
          onClick={() => { setStatusFilter(''); setPage(0); }}
          className={`px-4 py-2 rounded-lg text-sm font-medium transition ${
            !statusFilter ? 'bg-primary text-white' : 'bg-white dark:bg-gray-800 border border-border hover:bg-muted'
          }`}
        >
          Tất cả
        </button>
        {Object.entries(statusConfig).map(([key, config]) => (
          <button
            key={key}
            onClick={() => { setStatusFilter(key); setPage(0); }}
            className={`px-4 py-2 rounded-lg text-sm font-medium transition ${
              statusFilter === key ? 'bg-primary text-white' : 'bg-white dark:bg-gray-800 border border-border hover:bg-muted'
            }`}
          >
            {config.label}
          </button>
        ))}
      </div>

      {/* Orders List */}
      <div className="space-y-4">
        {isLoading ? (
          Array.from({ length: 3 }).map((_, i) => (
            <div key={i} className="bg-white dark:bg-gray-800 rounded-xl border border-border p-5">
              <Skeleton className="h-24 w-full" />
            </div>
          ))
        ) : orders.length === 0 ? (
          <div className="bg-white dark:bg-gray-800 rounded-xl border border-border p-12 text-center">
            <ShoppingBag className="w-12 h-12 mx-auto text-muted-foreground mb-3" />
            <p className="text-muted-foreground">Không có đơn hàng nào</p>
          </div>
        ) : (
          orders.map((order) => {
            const status = statusConfig[order.status] || { label: order.status, variant: 'default' as const };
            return (
              <div key={order.id} className="bg-white dark:bg-gray-800 rounded-xl border border-border overflow-hidden">
                <div className="flex items-center justify-between px-5 py-3 bg-muted/30 border-b border-border">
                  <div className="flex items-center gap-4">
                    <span className="text-sm font-semibold">#{order.orderNumber}</span>
                    <Badge variant={status.variant}>{status.label}</Badge>
                  </div>
                  <span className="text-xs text-muted-foreground">{formatDate(order.createdAt)}</span>
                </div>
                <div className="p-5">
                  <div className="space-y-3">
                    {(order.items || []).slice(0, 3).map((item) => (
                      <div key={item.id} className="flex items-center gap-3">
                        <img
                          src={getImageUrl(item.productImage)}
                          alt={item.productName}
                          className="w-12 h-12 rounded-lg object-cover bg-muted"
                        />
                        <div className="flex-1 min-w-0">
                          <p className="text-sm font-medium truncate">{item.productName}</p>
                          <p className="text-xs text-muted-foreground">x{item.quantity} · {formatCurrency(item.price)}</p>
                        </div>
                        <span className="text-sm font-semibold">{formatCurrency(item.subtotal)}</span>
                      </div>
                    ))}
                    {(order.items || []).length > 3 && (
                      <p className="text-xs text-muted-foreground">
                        +{order.items.length - 3} sản phẩm khác
                      </p>
                    )}
                  </div>
                  <div className="flex items-center justify-between mt-4 pt-4 border-t border-border">
                    <div className="text-sm text-muted-foreground">
                      {order.shippingAddress?.fullName} · {order.shippingAddress?.phone}
                    </div>
                    <div className="text-right">
                      <p className="text-lg font-bold text-primary">{formatCurrency(order.totalAmount)}</p>
                      <p className="text-xs text-muted-foreground capitalize">
                        {order.paymentMethod?.replace(/_/g, ' ')?.toLowerCase() || 'COD'}
                      </p>
                    </div>
                  </div>

                  {/* Action Buttons */}
                  {(NEXT_STATUS_MAP[order.status] || []).length > 0 && (
                    <div className="flex items-center gap-2 mt-3 pt-3 border-t border-border">
                      {NEXT_STATUS_MAP[order.status].map((action) => (
                        <button
                          key={action.value}
                          onClick={() => setConfirmDialog({
                            open: true,
                            orderId: order.id,
                            orderNumber: order.orderNumber,
                            newStatus: action.value,
                            label: action.label,
                          })}
                          className={`px-4 py-2 text-sm font-medium rounded-lg transition-colors ${action.color}`}
                        >
                          {action.label}
                        </button>
                      ))}
                    </div>
                  )}
                </div>
              </div>
            );
          })
        )}
      </div>

      {totalPages > 1 && (
        <Pagination
          currentPage={page + 1}
          totalPages={totalPages}
          onPageChange={(p) => setPage(p - 1)}
        />
      )}

      {/* Confirm Dialog */}
      {confirmDialog.open && (
        <div className="fixed inset-0 z-50 flex items-center justify-center">
          <div className="fixed inset-0 bg-black/50" onClick={() => !updating && setConfirmDialog({ open: false })} />
          <div className="relative bg-white dark:bg-gray-800 rounded-xl shadow-xl p-6 w-full max-w-md mx-4">
            <h3 className="text-lg font-semibold mb-2">Xác nhận cập nhật</h3>
            <p className="text-muted-foreground mb-6">
              Bạn có chắc chắn muốn <strong>{confirmDialog.label?.toLowerCase()}</strong> đơn hàng{' '}
              <strong>#{confirmDialog.orderNumber}</strong>?
            </p>
            <div className="flex justify-end gap-3">
              <button
                onClick={() => setConfirmDialog({ open: false })}
                disabled={updating}
                className="px-4 py-2 text-sm font-medium rounded-lg border border-border hover:bg-muted transition-colors"
              >
                Hủy bỏ
              </button>
              <button
                onClick={handleUpdateStatus}
                disabled={updating}
                className={`px-4 py-2 text-sm font-medium rounded-lg transition-colors ${
                  confirmDialog.newStatus === 'CANCELLED'
                    ? 'bg-red-600 hover:bg-red-700 text-white'
                    : 'bg-blue-600 hover:bg-blue-700 text-white'
                } disabled:opacity-50`}
              >
                {updating ? 'Đang xử lý...' : 'Xác nhận'}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
