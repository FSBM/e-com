# E-Commerce Backend

This is a simple e-com backend with APIs built with Spring Boot and MongoDB. It handles products, carts, orders, and Razorpay payments.

## Tech Stack
- **Spring Boot 3.2.5** (Java 21)
- **MongoDB**
- **Razorpay** for payments

## How it works
1.  **Products**: Admin adds products.
2.  **Shopping**: Users add items to their **Cart**.
3.  **Checkout**: Cart serves as the base for an **Order**.
4.  **Payment**: We use **Razorpay** to process payments. When a payment is successful, a Webhook updates the order status to `PAID`.

## API Endpoints

### Products
- `POST /api/products` - Add a product
- `GET /api/products` - List all products

### Cart
- `POST /api/cart/add` - Add item to cart
- `GET /api/cart/{userId}` - View cart
- `DELETE /api/cart/{userId}/clear` - Clear cart

### Orders
- `POST /api/orders` - Create order from cart
- `GET /api/orders/{orderId}` - View order details

### Payments
- `POST /api/payments/create` - Start Razorpay payment
- `POST /api/webhooks/payment` - Razorpay Webhook (verifies signature and updates order)

That's it!
