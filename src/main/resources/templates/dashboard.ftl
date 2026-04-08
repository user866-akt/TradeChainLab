<!DOCTYPE html>
<html>
<head>
    <title>Dashboard - TradeChainLab</title>
    <link rel="stylesheet" href="/css/style.css">
</head>
<body>
<div class="container">
    <h1>Welcome, ${username}!</h1>

    <div class="dashboard-info">
        <h3>Your Profile</h3>
        <p><strong>Username:</strong> ${username}</p>
        <p><strong>Email:</strong> ${email}</p>
        <p><strong>Role:</strong> ${role}</p>
    </div>

    <div class="dashboard-actions">
        <h3>Quick Actions</h3>
        <a href="/logout" class="btn btn-danger">Logout</a>
    </div>
</div>
</body>
</html>