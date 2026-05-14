<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="true" %>
<%@ page import="com.ecommerce.model.User" %>
<%
    User currentUser = (User) session.getAttribute("user");
    if (currentUser == null) {
        response.sendRedirect("login.html");
        return;
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Shopping Cart - ShopOnline</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background: #f5f7fa; color: #333; }
        header { background: linear-gradient(135deg, #2c3e50, #3498db); color: white; padding: 20px 40px; display: flex; justify-content: space-between; align-items: center; box-shadow: 0 4px 12px rgba(0,0,0,0.15); }
        header .logo { font-size: 28px; font-weight: bold; }
        header .user-info a { color: white; text-decoration: none; background: rgba(255,255,255,0.2); padding: 8px 16px; border-radius: 6px; }
        .container { max-width: 800px; margin: 30px auto; padding: 0 20px; }
        h2 { margin-bottom: 20px; }
        .cart-item { background: white; border-radius: 12px; padding: 20px; margin-bottom: 15px; box-shadow: 0 4px 12px rgba(0,0,0,0.08); display: flex; justify-content: space-between; align-items: center; }
        .cart-item img { width: 80px; height: 80px; object-fit: cover; border-radius: 8px; margin-right: 15px; }
        .item-info { flex: 1; }
        .item-info h4 { margin-bottom: 5px; }
        .item-price { font-weight: bold; color: #27ae60; }
        .remove-btn { background: #e74c3c; color: white; border: none; padding: 6px 12px; border-radius: 6px; cursor: pointer; }
        .cart-summary { background: white; border-radius: 12px; padding: 20px; margin-top: 20px; box-shadow: 0 4px 12px rgba(0,0,0,0.08); }
        .total-row { display: flex; justify-content: space-between; font-size: 20px; font-weight: bold; margin-bottom: 15px; }
        .checkout-btn { background: #27ae60; color: white; border: none; padding: 12px 24px; border-radius: 8px; font-size: 16px; cursor: pointer; width: 100%; }
        .checkout-btn:disabled { background: #aaa; cursor: not-allowed; }
        .back-link { color: #3498db; text-decoration: none; font-weight: 500; display: inline-block; margin-bottom: 20px; }
        footer { text-align: center; padding: 20px; color: #777; }
    </style>
</head>
<body>
    <header>
        <div class="logo">🛒 ShopOnline</div>
        <div class="user-info">
            <span>👋 <%= currentUser.getUsername() %></span>
            <a href="index.jsp">Home</a>
            <a href="purchases.jsp">Purchases</a>
            <a href="javascript:void(0)" onclick="logout()">Logout</a>
        </div>
    </header>
    <div class="container">
        <a href="index.jsp" class="back-link">← Continue Shopping</a>
        <h2>🛒 My Cart</h2>
        <div id="cartContainer">Loading cart...</div>
        <div id="cartSummary" class="cart-summary" style="display: none;">
            <div class="total-row">
                <span>Total:</span>
                <span id="cartTotal" style="color:#27ae60;">$0.00</span>
            </div>
            <button id="checkoutButton" class="checkout-btn" onclick="checkout()">Checkout</button>
        </div>
        <p id="checkoutMessage" style="margin-top:10px; font-weight:bold; text-align:center;"></p>
    </div>
    <footer>&copy; 2026 ShopOnline</footer>

    <script>
        function loadCart() {
            fetch('api/cart')
                .then(res => res.json())
                .then(items => {
                    const container = document.getElementById('cartContainer');
                    const summary = document.getElementById('cartSummary');
                    const checkoutBtn = document.getElementById('checkoutButton');
                    const totalSpan = document.getElementById('cartTotal');

                    if (!items || items.length === 0) {
                        container.innerHTML = '<p>Your cart is empty.</p>';
                        summary.style.display = 'none';
                        return;
                    }

                    // عرض العناصر
                    let html = '';
                    let total = 0;
                    items.forEach(item => {
                        total += item.productPrice;
                        html += `
                            <div class="cart-item">
                                <img src="${item.productImageUrl || 'https://via.placeholder.com/80'}" alt="${item.productName}">
                                <div class="item-info">
                                    <h4>${item.productName}</h4>
                                    <div class="item-price">$${item.productPrice.toFixed(2)}</div>
                                </div>
                                <button class="remove-btn" onclick="removeItem(${item.id})">Remove</button>
                            </div>
                        `;
                    });
                    container.innerHTML = html;

                    // عرض الإجمالي وزر الدفع
                    totalSpan.textContent = '$' + total.toFixed(2);
                    summary.style.display = 'block';
                    checkoutBtn.disabled = false;
                })
                .catch(err => {
                    document.getElementById('cartContainer').innerHTML = '<p>Failed to load cart.</p>';
                });
        }

        function removeItem(cartId) {
            fetch('api/cart/remove', {
                method: 'POST',
                headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
                body: 'cartId=' + cartId
            })
            .then(res => res.json())
            .then(data => {
                alert(data.message);
                loadCart(); // إعادة تحميل العربة بعد الحذف
            });
        }

        function checkout() {
            fetch('api/cart/checkout', { method: 'POST' })
                .then(res => res.json())
                .then(data => {
                    const msg = document.getElementById('checkoutMessage');
                    if (data.message) {
                        msg.style.color = 'green';
                        msg.textContent = data.message;
                        setTimeout(() => window.location.href = 'purchases.jsp', 2000);
                    } else {
                        msg.style.color = 'red';
                        msg.textContent = data.error || 'Checkout failed.';
                    }
                })
                .catch(err => {
                    document.getElementById('checkoutMessage').textContent = 'Network error.';
                });
        }

        function logout() {
            fetch('api/users/logout', { method: 'POST' })
                .then(() => window.location.href = 'index.jsp');
        }

        // تحميل السلة عند فتح الصفحة
        loadCart();
    </script>
</body>
</html>