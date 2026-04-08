<#import "spring.ftl" as spring />
<!DOCTYPE html>
<html>
<head>
    <title>Login - TradeChainLab</title>
    <link rel="stylesheet" href="/css/style.css">
</head>
<body>
<div class="container">
    <h2>Login to TradeChainLab</h2>

    <#-- Альтернативный способ - проверяем наличие параметров через RequestParameters?has_content -->
    <#if RequestParameters??>
        <#if RequestParameters.logout??>
            <div class="alert alert-success">You have been logged out</div>
        </#if>

        <#if RequestParameters.error??>
            <div class="alert alert-danger">Invalid username/email or password</div>
        </#if>

        <#if RequestParameters.registered??>
            <div class="alert alert-success">Registration successful! Please login.</div>
        </#if>
    </#if>

    <form action="/login" method="post">
        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>

        <div class="form-group">
            <label for="username">Username or Email:</label>
            <input type="text" id="username" name="username" required>
        </div>

        <div class="form-group">
            <label for="password">Password:</label>
            <input type="password" id="password" name="password" required>
        </div>

        <button type="submit" class="btn btn-primary">Login</button>
    </form>

    <p class="text-center">Don't have an account? <a href="/register">Register here</a></p>
</div>
</body>
</html>