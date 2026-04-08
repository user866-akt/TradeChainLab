<!DOCTYPE html>
<html>
<head>
    <title>Email Confirmation - TradeChainLab</title>
    <link rel="stylesheet" href="/css/style.css">
</head>
<body>
<div class="container">
    <#if success>
        <div class="alert alert-success">
            <h3>✓ Email Confirmed!</h3>
            <p>${message}</p>
            <a href="/login" class="btn">Go to Login</a>
        </div>
    <#else>
        <div class="alert alert-danger">
            <h3>✗ Confirmation Failed</h3>
            <p>${message}</p>
            <a href="/register" class="btn">Register Again</a>
        </div>
    </#if>
</div>
</body>
</html>