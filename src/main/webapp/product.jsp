<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="true" %>
<%@ page import="com.ecommerce.model.User" %>
<%
    User currentUser = (User) session.getAttribute("user");
    String productId = request.getParameter("id");
    if (productId == null || productId.trim().isEmpty()) {
        response.sendRedirect("index.jsp");
        return;
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Product Details - ShopOnline</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background-color: #f5f7fa; color: #333; }
        header { background: linear-gradient(135deg, #2c3e50, #3498db); color: white; padding: 20px 40px; display: flex; justify-content: space-between; align-items: center; box-shadow: 0 4px 12px rgba(0,0,0,0.15); }
        header .logo { font-size: 28px; font-weight: bold; letter-spacing: 1px; }
        header .user-info { display: flex; align-items: center; gap: 20px; }
        header .user-info a, header .user-info button { color: white; text-decoration: none; background: rgba(255,255,255,0.2); padding: 8px 16px; border-radius: 6px; transition: background 0.3s; border: none; font-size: 16px; cursor: pointer; }
        header .user-info a:hover, header .user-info button:hover { background: rgba(255,255,255,0.4); }
        .container { max-width: 900px; margin: 30px auto; padding: 0 20px; }
        .back-link { display: inline-block; margin-bottom: 20px; color: #3498db; text-decoration: none; font-weight: 500; }
        .product-detail { background: white; border-radius: 12px; padding: 30px; box-shadow: 0 4px 15px rgba(0,0,0,0.05); display: flex; flex-wrap: wrap; gap: 30px; margin-bottom: 30px; }
        .product-detail img { width: 300px; height: 300px; object-fit: cover; border-radius: 12px; background: #eee; }
        .product-info { flex: 1; }
        .product-info h2 { font-size: 28px; margin-bottom: 10px; }
        .product-info .price { font-size: 32px; color: #27ae60; font-weight: bold; margin-bottom: 15px; }
        .product-info .description { font-size: 16px; color: #555; line-height: 1.6; margin-bottom: 20px; }
        .average-rating { font-size: 20px; color: #f39c12; margin-bottom: 20px; }
        .reviews-section { background: white; border-radius: 12px; padding: 30px; box-shadow: 0 4px 15px rgba(0,0,0,0.05); }
        .review-card { border-bottom: 1px solid #eee; padding: 15px 0; }
        .review-card:last-child { border-bottom: none; }
        .review-card .reviewer { font-weight: bold; margin-bottom: 5px; }
        .review-card .stars { color: #f39c12; }
        .review-card .comment { color: #555; margin-top: 5px; }
        .review-form { background: white; border-radius: 12px; padding: 30px; box-shadow: 0 4px 15px rgba(0,0,0,0.05); margin-top: 30px; }
        .review-form select, .review-form textarea, .review-form button { width: 100%; padding: 12px; margin-bottom: 15px; border: 1px solid #ddd; border-radius: 8px; font-size: 16px; }
        .review-form button { background: #27ae60; color: white; border: none; cursor: pointer; transition: background 0.3s; }
        .review-form button:hover { background: #219a52; }
        footer { text-align: center; padding: 20px; margin-top: 50px; color: #777; border-top: 1px solid #eee; }
        @media (max-width: 700px) {
            .product-detail { flex-direction: column; }
            .product-detail img { width: 100%; height: auto; }
        }
    </style>
</head>
<body>
    <header>
        <div class="logo">🛒 ShopOnline</div>
        <div class="user-info">
            <% if (currentUser != null) { %>
                <span>👋 <strong><%= currentUser.getUsername() %></strong></span>
                <% if ("admin".equals(currentUser.getRole())) { %>
                    <a href="admin.html" style="background:#f39c12;">⚙️ Admin Panel</a>
                <% } %>
                <a href="javascript:void(0)" onclick="logout()">Logout</a>
            <% } else { %>
                <a href="login.html">Login</a>
                <a href="register.html">Register</a>
            <% } %>
        </div>
    </header>

    <div class="container">
        <a href="index.jsp" class="back-link">← Back to products</a>
        <div id="productContainer">Loading product...</div>
        <div id="reviewsContainer"></div>
        <% if (currentUser != null) { %>
            <div class="review-form">
                <h3>✍️ Leave a Review</h3>
                <select id="ratingSelect">
                    <option value="5">★★★★★ (5)</option>
                    <option value="4">★★★★☆ (4)</option>
                    <option value="3">★★★☆☆ (3)</option>
                    <option value="2">★★☆☆☆ (2)</option>
                    <option value="1">★☆☆☆☆ (1)</option>
                </select>
                <textarea id="commentBox" placeholder="Write your comment..."></textarea>
                <button onclick="submitReview()">Submit Review</button>
                <div id="reviewMessage" style="margin-top:10px; font-weight:bold;"></div>
            </div>
        <% } %>
    </div>

    <footer>&copy; 2026 ShopOnline. All rights reserved.</footer>

    <script>
        const productId = "<%= productId %>";

        // جلب تفاصيل المنتج
        fetch('api/products?id=' + productId)
            .then(res => res.json())
            .then(product => {
                const container = document.getElementById('productContainer');
                container.innerHTML = `
                    <div class="product-detail">
                        <img src="${product.imageUrl || 'https://via.placeholder.com/300'}" alt="${product.name}">
                        <div class="product-info">
                            <h2>${product.name}</h2>
                            <div class="price">$${product.price.toFixed(2)}</div>
                            <p class="description">${product.description || 'No description'}</p>
                            <div class="average-rating" id="avgRating">⭐ Loading rating...</div>
                        </div>
                    </div>
                `;
            })
            .catch(err => {
                document.getElementById('productContainer').innerHTML = '<p>Failed to load product.</p>';
            });

        // جلب التقييمات وعرضها مع المتوسط
        fetch('api/reviews?productId=' + productId)
            .then(res => res.json())
            .then(reviews => {
                const container = document.getElementById('reviewsContainer');
                if (!reviews || reviews.length === 0) {
                    container.innerHTML = '<div class="reviews-section"><p>No reviews yet. Be the first to review!</p></div>';
                    document.getElementById('avgRating').innerHTML = '⭐ No ratings yet';
                    return;
                }

                // حساب المتوسط
                let sum = 0;
                reviews.forEach(r => sum += r.rating);
                const avg = (sum / reviews.length).toFixed(1);
                document.getElementById('avgRating').innerHTML = '⭐ ' + avg + ' (' + reviews.length + ' reviews)';

                // عرض البطاقات مع اسم المستخدم
                let html = '<div class="reviews-section"><h3>📝 Customer Reviews</h3>';
                reviews.forEach(r => {
                    const stars = '★'.repeat(r.rating) + '☆'.repeat(5 - r.rating);
                    html += `
                        <div class="review-card">
                            <div class="reviewer"><strong>${r.username || 'Anonymous'}</strong> - <span class="stars">${stars}</span></div>
                            <div class="comment">${r.comment || 'No comment'}</div>
                            <small>${r.createdAt || ''}</small>
                        </div>
                    `;
                });
                html += '</div>';
                container.innerHTML = html;
            })
            .catch(err => {
                document.getElementById('reviewsContainer').innerHTML = '<p>Failed to load reviews.</p>';
            });

        function submitReview() {
            const rating = document.getElementById('ratingSelect').value;
            const comment = document.getElementById('commentBox').value.trim();
            const msg = document.getElementById('reviewMessage');

            if (!comment) {
                msg.style.color = 'red';
                msg.textContent = 'Please write a comment.';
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
                    msg.style.color = 'green';
                    msg.textContent = data.message;
                    // إعادة تحميل التقييمات بعد ثانيتين
                    setTimeout(() => location.reload(), 1500);
                } else {
                    msg.style.color = 'red';
                    msg.textContent = data.error || 'Failed to submit review.';
                }
            })
            .catch(err => {
                msg.style.color = 'red';
                msg.textContent = 'Network error.';
            });
        }

        function logout() {
            fetch('api/users/logout', { method: 'POST' })
                .then(() => window.location.href = 'index.jsp')
                .catch(() => window.location.reload());
        }
    </script>
</body>
</html>