'use client';

import { useEffect, useState, Suspense } from 'react';
import { useRouter, useSearchParams } from 'next/navigation';
import { loadStripe } from '@stripe/stripe-js';
import { Elements, PaymentElement, useStripe, useElements } from '@stripe/react-stripe-js';
import { PayPalScriptProvider, PayPalButtons } from '@paypal/react-paypal-js';
import { ArrowLeft, CreditCard, Loader2, CheckCircle2, ShieldCheck } from 'lucide-react';
import { orderService, paymentService } from '@/services';
import { OrderResponse } from '@/types';
import { formatCurrency } from '@/lib/utils';
import Button from '@/components/ui/Button';
import toast from 'react-hot-toast';
import Link from 'next/link';

const stripePromise = process.env.NEXT_PUBLIC_STRIPE_PUBLISHABLE_KEY
  ? loadStripe(process.env.NEXT_PUBLIC_STRIPE_PUBLISHABLE_KEY)
  : null;

// ==================== Stripe Checkout Form ====================
function StripeCheckoutForm({ order, onSuccess }: { order: OrderResponse; onSuccess: () => void }) {
  const stripe = useStripe();
  const elements = useElements();
  const [isProcessing, setIsProcessing] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!stripe || !elements) return;

    setIsProcessing(true);
    setError(null);

    try {
      const { error: submitError } = await elements.submit();
      if (submitError) {
        setError(submitError.message || 'Có lỗi xảy ra');
        setIsProcessing(false);
        return;
      }

      const { error: confirmError, paymentIntent } = await stripe.confirmPayment({
        elements,
        confirmParams: {
          return_url: `${window.location.origin}/orders/${order.id}?success=true`,
        },
        redirect: 'if_required',
      });

      if (confirmError) {
        setError(confirmError.message || 'Thanh toán thất bại');
        setIsProcessing(false);
      } else if (paymentIntent && paymentIntent.status === 'succeeded') {
        // Confirm payment on backend
        await paymentService.confirmPayment(paymentIntent.id);
        toast.success('Thanh toán thành công!');
        onSuccess();
      }
    } catch (err: any) {
      setError(err?.message || 'Có lỗi xảy ra khi thanh toán');
      setIsProcessing(false);
    }
  };

  return (
    <form onSubmit={handleSubmit} className="space-y-6">
      <div className="bg-card border rounded-xl p-6">
        <h3 className="font-semibold mb-4 flex items-center gap-2">
          <CreditCard className="w-5 h-5 text-primary" />
          Thông tin thẻ
        </h3>
        <PaymentElement
          options={{
            layout: 'tabs',
          }}
        />
      </div>

      {error && (
        <div className="bg-red-50 dark:bg-red-900/20 border border-red-200 dark:border-red-800 rounded-lg p-4 text-red-600 dark:text-red-400 text-sm">
          {error}
        </div>
      )}

      <Button
        type="submit"
        disabled={!stripe || !elements || isProcessing}
        isLoading={isProcessing}
        className="w-full"
        size="lg"
      >
        {isProcessing ? 'Đang xử lý...' : `Thanh toán ${formatCurrency(order.totalAmount)}`}
      </Button>
    </form>
  );
}

// ==================== PayPal Checkout ====================
function PayPalCheckout({ order, onSuccess }: { order: OrderResponse; onSuccess: () => void }) {
  const [error, setError] = useState<string | null>(null);

  return (
    <div className="space-y-6">
      <div className="bg-card border rounded-xl p-6">
        <h3 className="font-semibold mb-4">Thanh toán qua PayPal</h3>
        <p className="text-sm text-muted-foreground mb-4">
          Bạn sẽ được chuyển đến PayPal để hoàn tất thanh toán.
        </p>

        <PayPalButtons
          style={{
            layout: 'vertical',
            color: 'gold',
            shape: 'rect',
            label: 'paypal',
            height: 50,
          }}
          createOrder={async () => {
            try {
              const result = await paymentService.createPayPalOrder(order.id);
              return result.paypalOrderId;
            } catch (err: any) {
              setError(err?.response?.data?.message || 'Không thể tạo đơn PayPal');
              throw err;
            }
          }}
          onApprove={async (data) => {
            try {
              await paymentService.capturePayPalOrder(data.orderID);
              toast.success('Thanh toán PayPal thành công!');
              onSuccess();
            } catch (err: any) {
              setError(err?.response?.data?.message || 'Xác nhận thanh toán thất bại');
            }
          }}
          onError={(err) => {
            console.error('PayPal error:', err);
            setError('Có lỗi xảy ra với PayPal');
          }}
          onCancel={() => {
            toast('Bạn đã hủy thanh toán PayPal', { icon: '⚠️' });
          }}
        />
      </div>

      {error && (
        <div className="bg-red-50 dark:bg-red-900/20 border border-red-200 dark:border-red-800 rounded-lg p-4 text-red-600 dark:text-red-400 text-sm">
          {error}
        </div>
      )}
    </div>
  );
}

// ==================== Payment Page Content ====================
function PaymentContent() {
  const router = useRouter();
  const searchParams = useSearchParams();
  const orderId = searchParams.get('orderId');
  const method = searchParams.get('method');

  const [order, setOrder] = useState<OrderResponse | null>(null);
  const [clientSecret, setClientSecret] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [isCompleted, setIsCompleted] = useState(false);

  useEffect(() => {
    if (!orderId || !method) {
      router.push('/checkout');
      return;
    }

    const initPayment = async () => {
      try {
        setIsLoading(true);
        const orderData = await orderService.getOrderById(orderId);
        setOrder(orderData);

        if (orderData.paymentStatus === 'COMPLETED') {
          setIsCompleted(true);
          setIsLoading(false);
          return;
        }

        // For Stripe, create payment intent
        if (method === 'STRIPE') {
          const intent = await paymentService.createPaymentIntent(orderId);
          setClientSecret(intent.clientSecret);
        }
      } catch (error: any) {
        console.error('Failed to init payment:', error);
        toast.error(error?.response?.data?.message || 'Không thể tải thông tin thanh toán');
      } finally {
        setIsLoading(false);
      }
    };

    initPayment();
  }, [orderId, method, router]);

  const handlePaymentSuccess = () => {
    setIsCompleted(true);
    setTimeout(() => {
      router.push(`/orders/${orderId}?success=true`);
    }, 2000);
  };

  if (isLoading) {
    return (
      <div className="container-custom py-12 max-w-lg">
        <div className="flex flex-col items-center justify-center gap-4 py-20">
          <Loader2 className="w-8 h-8 animate-spin text-primary" />
          <p className="text-muted-foreground">Đang tải thông tin thanh toán...</p>
        </div>
      </div>
    );
  }

  if (isCompleted) {
    return (
      <div className="container-custom py-12 max-w-lg">
        <div className="bg-card border rounded-xl p-8 text-center">
          <CheckCircle2 className="w-16 h-16 text-green-500 mx-auto mb-4" />
          <h2 className="text-xl font-bold mb-2">Thanh toán thành công!</h2>
          <p className="text-muted-foreground mb-6">
            Đơn hàng #{order?.orderNumber} đã được thanh toán.
          </p>
          <Link href={`/orders/${orderId}`}>
            <Button>Xem đơn hàng</Button>
          </Link>
        </div>
      </div>
    );
  }

  if (!order) {
    return (
      <div className="container-custom py-12 max-w-lg">
        <div className="text-center py-20">
          <p className="text-muted-foreground">Không tìm thấy đơn hàng</p>
          <Link href="/checkout" className="text-primary hover:underline mt-2 inline-block">
            Quay lại thanh toán
          </Link>
        </div>
      </div>
    );
  }

  return (
    <div className="container-custom py-8 max-w-lg">
      <Link href="/checkout" className="flex items-center gap-2 text-sm text-muted-foreground hover:text-foreground mb-6">
        <ArrowLeft className="w-4 h-4" />
        Quay lại
      </Link>

      <h1 className="text-2xl font-bold mb-2">Thanh toán</h1>
      <p className="text-muted-foreground mb-6">
        Đơn hàng #{order.orderNumber}
      </p>

      {/* Order Summary */}
      <div className="bg-card border rounded-xl p-6 mb-6">
        <h3 className="font-semibold mb-3">Tóm tắt đơn hàng</h3>
        <div className="space-y-2 text-sm">
          <div className="flex justify-between">
            <span className="text-muted-foreground">Tạm tính</span>
            <span>{formatCurrency(order.subtotal)}</span>
          </div>
          <div className="flex justify-between">
            <span className="text-muted-foreground">Phí vận chuyển</span>
            <span>{order.shippingFee === 0 ? <span className="text-green-600">Miễn phí</span> : formatCurrency(order.shippingFee)}</span>
          </div>
          {order.discountAmount > 0 && (
            <div className="flex justify-between text-green-600">
              <span>Giảm giá</span>
              <span>-{formatCurrency(order.discountAmount)}</span>
            </div>
          )}
          <div className="border-t pt-2 flex justify-between font-bold text-lg">
            <span>Tổng cộng</span>
            <span className="text-destructive">{formatCurrency(order.totalAmount)}</span>
          </div>
        </div>
      </div>

      {/* Payment Form */}
      {method === 'STRIPE' && clientSecret && stripePromise && (
        <Elements
          stripe={stripePromise}
          options={{
            clientSecret,
            appearance: {
              theme: 'stripe',
              variables: {
                colorPrimary: '#6366f1',
                borderRadius: '8px',
              },
            },
          }}
        >
          <StripeCheckoutForm order={order} onSuccess={handlePaymentSuccess} />
        </Elements>
      )}

      {method === 'PAYPAL' && (
        <PayPalScriptProvider
          options={{
            clientId: process.env.NEXT_PUBLIC_PAYPAL_CLIENT_ID || 'sb',
            currency: order.currency?.toUpperCase() || 'USD',
            intent: 'capture',
          }}
        >
          <PayPalCheckout order={order} onSuccess={handlePaymentSuccess} />
        </PayPalScriptProvider>
      )}

      <div className="flex items-center justify-center gap-2 mt-6 text-xs text-muted-foreground">
        <ShieldCheck className="w-3.5 h-3.5" />
        <span>Giao dịch an toàn và bảo mật bởi {method === 'PAYPAL' ? 'PayPal' : 'Stripe'}</span>
      </div>
    </div>
  );
}

// ==================== Main Page ====================
export default function PaymentPage() {
  return (
    <Suspense
      fallback={
        <div className="container-custom py-12 max-w-lg">
          <div className="flex flex-col items-center justify-center gap-4 py-20">
            <Loader2 className="w-8 h-8 animate-spin text-primary" />
            <p className="text-muted-foreground">Đang tải...</p>
          </div>
        </div>
      }
    >
      <PaymentContent />
    </Suspense>
  );
}
