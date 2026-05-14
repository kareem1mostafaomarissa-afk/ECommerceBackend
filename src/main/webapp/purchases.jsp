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
    <title>My Purchases - ShopOnline</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background: #f5f7fa; color: #333; }
        header { background: linear-gradient(135deg, #2c3e50, #3498db); color: white; padding: 20px 40px; display: flex; justify-content: space-between; align-items: center; box-shadow: 0 4px 12px rgba(0,0,0,0.15); }
        header .logo { font-size: 28px; font-weight: bold; }
        header .user-info a { color: white; text-decoration: none; background: rgba(255,255,255,0.2); padding: 8px 16px; border-radius: 6px; }
        .container { max-width: 800px; margin: 30px auto; padding: 0 20px; }
        h2 { margin-bottom: 20px; }
        .purchase-card { background: white; border-radius: 12px; padding: 20px; margin-bottom: 15px; box-shadow: 0 4px 12px rgba(0,0,0,0.08); display: flex; justify-content: space-between; align-items: center; }
        .purchase-info h4 { margin-bottom: 5px; }
        .purchase-price { font-weight: bold; color: #27ae60; }
        .total-container { background: white; border-radius: 12px; padding: 20px; margin-top: 20px; text-align: right; font-size: 20px; font-weight: bold; color: #2c3e50; box-shadow: 0 4px 12px rgba(0,0,0,0.08); }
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
            <a href="cart.jsp">Cart</a>
            <a href="javascript:void(0)" onclick="logout()">Logout</a>
        </div>
    </header>
    <div class="container">
        <a href="index.jsp" class="back-link">← Back to Home</a>
        <h2>📦 My Purchases</h2>
        <div id="purchasesContainer">Loading...</div>
        <div id="totalContainer" class="total-container" style="display: none;"></div>
    </div>
    <footer>&copy; 2026 ShopOnline</footer>

    <script>
        fetch('api/purchases')
            .then(res => res.json())
            .then(purchases => {
                const container = document.getElementById('purchasesContainer');
                const totalDiv = document.getElementById('totalContainer');

                if (!purchases || purchases.length === 0) {
                    container.innerHTML = '<p>You have not purchased any products yet.</p>';
                    totalDiv.style.display = 'none';
                    return;
                }

                // عرض البطاقات
                container.innerHTML = '';
                let total = 0;
                purchases.forEach(p => {
                    total += p.productPrice;
                    const card = document.createElement('div');
                    card.className = 'purchase-card';
                    card.innerHTML = `
                        <div class="purchase-info">
                            <h4>${p.productName}</h4>
                            <small>Purchased on: ${p.purchaseDate}</small>
                        </div>
                        <div class="purchase-price">$${p.productPrice.toFixed(2)}</div>
                    `;
                    container.appendChild(card);
                });

                // عرض الإجمالي
                totalDiv.style.display = 'block';
                totalDiv.innerHTML = `Total Spent: <span style="color:#27ae60;">$${total.toFixed(2)}</span>`;
            })
            .catch(err => {
                document.getElementById('purchasesContainer').innerHTML = '<p>Failed to load purchases.</p>';
            });

        function logout() {
            fetch('api/users/logout', { method: 'POST' })
                .then(() => window.location.href = 'index.jsp');
        }
    </script>
</body>
</html>