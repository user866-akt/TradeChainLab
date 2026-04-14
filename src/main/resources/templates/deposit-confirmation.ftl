<!DOCTYPE html>
<html>
<head>
    <title>Deposit Confirmation - TradeChainLab</title>
    <link rel="stylesheet" href="/css/style.css">
</head>
<body>
<div class="container">
    <#if success>
        <div class="alert alert-success">
            <h3>✓ Deposit Confirmed!</h3>
            <p>${message}</p>
            <a href="/wallets" class="btn">View My Wallets</a>
            <a href="/dashboard" class="btn">Dashboard</a>
        </div>
    <#else>
        <div class="alert alert-danger">
            <h3>✗ Deposit Confirmation Failed</h3>
            <p>${message}</p>
            <a href="/deposit/new" class="btn">Create New Deposit</a>
        </div>
    </#if>
</div>
</body>
</html>