<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="true" %>
<%@ page import="com.ecommerce.model.User" %>
<%
    User currentUser = (User) session.getAttribute("user");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>ShopOnline - Home</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background-color: #f5f7fa; color: #333; }
        header { background: linear-gradient(135deg, #2c3e50, #3498db); color: white; padding: 20px 40px; display: flex; justify-content: space-between; align-items: center; box-shadow: 0 4px 12px rgba(0,0,0,0.15); }
        header .logo { font-size: 28px; font-weight: bold; letter-spacing: 1px; }
        header .user-info { display: flex; align-items: center; gap: 20px; flex-wrap: wrap; }
        header .user-info a, header .user-info button { color: white; text-decoration: none; background: rgba(255,255,255,0.2); padding: 8px 16px; border-radius: 6px; transition: background 0.3s; border: none; font-size: 16px; cursor: pointer; }
        header .user-info a:hover, header .user-info button:hover { background: rgba(255,255,255,0.4); }
        .container { max-width: 1200px; margin: 30px auto; padding: 0 20px; }
        .welcome { background: white; padding: 25px; border-radius: 12px; box-shadow: 0 4px 15px rgba(0,0,0,0.05); margin-bottom: 30px; text-align: center; }
        .products-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(250px, 1fr)); gap: 25px; }
        .product-card { background: white; border-radius: 12px; overflow: hidden; box-shadow: 0 4px 12px rgba(0,0,0,0.08); transition: transform 0.3s, box-shadow 0.3s; }
        .product-card:hover { transform: translateY(-5px); box-shadow: 0 8px 20px rgba(0,0,0,0.15); }
        .product-card img { width: 100%; height: 180px; object-fit: cover; background: #eee; }
        .product-card .details { padding: 15px; }
        .product-card .name { font-size: 18px; font-weight: 600; margin-bottom: 5px; }
        .product-card .price { color: #27ae60; font-weight: bold; font-size: 20px; margin-bottom: 10px; }
        .product-card .description { font-size: 14px; color: #666; margin-bottom: 10px; line-height: 1.4; max-height: 60px; overflow: hidden; }
        .product-actions { display: flex; justify-content: space-between; align-items: center; margin-top: 10px; }
        .view-link { color: #3498db; font-weight: 500; text-decoration: none; }
        .view-link:hover { text-decoration: underline; }
        .btn { color: white; border: none; padding: 8px 12px; border-radius: 6px; cursor: pointer; font-weight: 500; font-size: 14px; text-decoration: none; display: inline-block; text-align: center; }
        .buy-btn { background: #e67e22; }
        .buy-btn:hover { background: #d35400; }
        .cart-btn { background: #3498db; }
        .cart-btn:hover { background: #2980b9; }
        .review-section { margin-top: 40px; background: white; padding: 25px; border-radius: 12px; box-shadow: 0 4px 15px rgba(0,0,0,0.05); }
        .review-section h2 { margin-bottom: 20px; color: #2c3e50; }
        .review-form textarea { width: 100%; height: 80px; padding: 10px; border: 1px solid #ddd; border-radius: 8px; resize: vertical; }
        .review-form select, .review-form button { padding: 10px; margin-top: 10px; border-radius: 6px; border: 1px solid #ddd; }
        .review-form button { background: #27ae60; color: white; border: none; cursor: pointer; transition: background 0.3s; }
        .review-form button:hover { background: #219a52; }
        footer { text-align: center; padding: 20px; margin-top: 50px; color: #777; border-top: 1px solid #eee; }

        /* Toast notification styles */
        .toast {
            position: fixed;
            top: 20px;
            right: 20px;
            background: #333;
            color: white;
            padding: 16px 24px;
            border-radius: 8px;
            box-shadow: 0 4px 15px rgba(0,0,0,0.2);
            z-index: 9999;
            display: flex;
            align-items: center;
            gap: 10px;
            font-size: 16px;
            font-weight: 500;
            opacity: 0;
            transform: translateX(100%);
            transition: all 0.3s ease;
            max-width: 350px;
        }
        .toast.show {
            opacity: 1;
            transform: translateX(0);
        }
        .toast.success { background: #27ae60; }
        .toast.error { background: #e74c3c; }
        .toast.info { background: #3498db; }
        .toast .icon { font-size: 20px; }
        .toast .message { flex: 1; }
        .toast .close-btn { background: none; border: none; color: white; font-size: 18px; cursor: pointer; padding: 0; line-height: 1; }
    </style>
</head>
<body>
    <header>
        <div class="logo">🛒 ShopOnline</div>
        <div class="user-info">
            <% if (currentUser != null) { %>
                <span>👋 <strong><%= currentUser.getUsername() %></strong></span>
                <% if ("admin".equals(currentUser.getRole())) { %>
                    <a href="admin.html" style="background: #f39c12; color: white;">⚙️ Admin Panel</a>
                <% } %>
                <a href="purchases.jsp">🛍️ My Purchases</a>
                <a href="cart.jsp">🛒 Cart</a>
                <a href="javascript:void(0)" onclick="logout()">Logout</a>
            <% } else { %>
                <a href="login.html">Login</a>
                <a href="register.html">Register</a>
            <% } %>
        </div>
    </header>

    <div class="container">
        <% if (currentUser != null) { %>
            <div class="welcome">
                <h2>Hello, <%= currentUser.getUsername() %>! 👋</h2>
                <p>Browse our latest products and leave your feedback.</p>
            </div>
        <% } %>

        <h2 style="margin-bottom: 20px; color: #2c3e50;">📦 All Products</h2>
        <div class="products-grid" id="productsContainer">
            <p>Loading products...</p>
        </div>

        <% if (currentUser != null) { %>
            <div class="review-section">
                <h2>📝 Leave a Review</h2>
                <div class="review-form">
                    <select id="productSelect" style="width: 100%; padding: 10px; margin-bottom: 10px; border-radius: 6px; border: 1px solid #ddd;">
                        <option value="">-- Select a product --</option>
                    </select>
                    <select id="rating" style="width: 100%; padding: 10px; margin-bottom: 10px; border-radius: 6px; border: 1px solid #ddd;">
                        <option value="5">★★★★★ (5)</option>
                        <option value="4">★★★★☆ (4)</option>
                        <option value="3">★★★☆☆ (3)</option>
                        <option value="2">★★☆☆☆ (2)</option>
                        <option value="1">★☆☆☆☆ (1)</option>
                    </select>
                    <textarea id="reviewComment" placeholder="Write your comment here..."></textarea>
                    <button onclick="submitReview()">Submit Review</button>
                </div>
            </div>
        <% } %>
    </div>

    <footer>
        &copy; 2026 ShopOnline. All rights reserved.
    </footer>

    <!-- Toast container -->
    <div id="toast" class="toast">
        <span class="icon"></span>
        <span class="message"></span>
        <button class="close-btn" onclick="hideToast()">&times;</button>
    </div>

    <script>
        // ---------- Toast functions ----------
        function showToast(message, type = 'info') {
            const toast = document.getElementById('toast');
            const iconSpan = toast.querySelector('.icon');
            const msgSpan = toast.querySelector('.message');

            // تحديد الأيقونة حسب النوع
            if (type === 'success') {
                iconSpan.textContent = '✓';
                toast.className = 'toast success';
            } else if (type === 'error') {
                iconSpan.textContent = '✕';
                toast.className = 'toast error';
            } else {
                iconSpan.textContent = 'ℹ';
                toast.className = 'toast info';
            }

            msgSpan.textContent = message;
            toast.classList.add('show');

            // إخفاء تلقائي بعد 4 ثوان
            setTimeout(hideToast, 4000);
        }

        function hideToast() {
            const toast = document.getElementById('toast');
            toast.classList.remove('show');
        }

        // ---------- Fetch products ----------
        fetch('api/products')
            .then(res => res.json())
            .then(products => {
                const container = document.getElementById('productsContainer');
                if (!products || products.length === 0) {
                    container.innerHTML = '<p>No products available yet.</p>';
                    return;
                }
                container.innerHTML = '';
                products.forEach(p => {
                    const card = document.createElement('div');
                    card.className = 'product-card';
                    card.innerHTML = `
                        <a href="product.jsp?id=${p.id}" style="text-decoration: none; color: inherit;">
                            <img src="${p.imageUrl || 'https://via.placeholder.com/300x180?text=No+Image'}" alt="${p.name}">
                        </a>
                        <div class="details">
                            <div class="name">${p.name}</div>
                            <div class="price">$${p.price.toFixed(2)}</div>
                            <div class="description">${p.description || 'No description'}</div>
                            <div class="product-actions">
                                <a href="product.jsp?id=${p.id}" class="view-link">Details →</a>
                                <div style="display: flex; gap: 8px;">
                                    <button class="btn cart-btn" onclick="addToCart(${p.id})">🛒 Add to Cart</button>
                                    <button class="btn buy-btn" onclick="buyProduct(${p.id})">Buy Now</button>
                                </div>
                            </div>
                        </div>
                    `;
                    container.appendChild(card);
                });

                const select = document.getElementById('productSelect');
                if (select) {
                    products.forEach(p => {
                        const option = document.createElement('option');
                        option.value = p.id;
                        option.textContent = p.name;
                        select.appendChild(option);
                    });
                }
            })
            .catch(err => {
                document.getElementById('productsContainer').innerHTML = '<p>Failed to load products.</p>';
                console.error(err);
            });

        function addToCart(productId) {
            fetch('api/cart/add', {
                method: 'POST',
                headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
                body: 'productId=' + productId
            })
            .then(res => res.json())
            .then(data => {
                if (data.message) {
                    showToast(data.message, 'success');
                } else {
                    showToast(data.error || 'Could not add to cart.', 'error');
                }
            })
            .catch(err => showToast('Network error.', 'error'));
        }

        function buyProduct(productId) {
            fetch('api/purchases/add', {
                method: 'POST',
                headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
                body: 'productId=' + productId
            })
            .then(res => res.json())
            .then(data => {
                if (data.message) {
                    showToast(data.message, 'success');
                } else {
                    showToast(data.error || 'Purchase failed.', 'error');
                }
            })
            .catch(err => showToast('Network error.', 'error'));
        }

        function submitReview() {
            const productId = document.getElementById('productSelect').value;
            const rating = document.getElementById('rating').value;
            const comment = document.getElementById('reviewComment').value;
            if (!productId) {
                showToast('Please select a product.', 'error');
                return;
            }
            fetch('api/reviews/submit', {
                method: 'POST',
                headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
                body: `productId=${productId}&rating=${rating}&comment=${encodeURIComponent(comment)}`
            })
            .then(res => res.json())
            .then(data => {
                if (data.message === 'Thank you for your review!') {
                    showToast(data.message, 'success');
                    document.getElementById('reviewComment').value = '';
                } else {
                    showToast(data.error || 'Failed to submit review.', 'error');
                }
            })
            .catch(err => showToast('Network error.', 'error'));
        }

        function logout() {
            fetch('api/users/logout', { method: 'POST' })
                .then(() => window.location.reload())
                .catch(() => window.location.reload());
        }
    </script>
</body>
</html>