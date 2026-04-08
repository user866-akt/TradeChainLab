<#import "spring.ftl" as spring />
<!DOCTYPE html>
<html>
<head>
    <title>Register - TradeChainLab</title>
    <link rel="stylesheet" href="/css/style.css">
</head>
<body>
<div class="container">
    <h2>Register</h2>

    <#if error??>
        <div class="alert alert-danger">${error}</div>
    </#if>

    <form action="/register" method="post">
        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>

        <div class="form-group">
            <label for="username">Username:</label>
            <input type="text" id="username" name="username" value="${(user.username)!''}" required>
        </div>

        <div class="form-group">
            <label for="email">Email:</label>
            <input type="email" id="email" name="email" value="${(user.email)!''}" required>
        </div>

        <div class="form-group">
            <label for="password">Password:</label>
            <input type="password" id="password" name="password" required>
        </div>

        <div class="form-group">
            <label for="confirmPassword">Confirm Password:</label>
            <input type="password" id="confirmPassword" name="confirmPassword" required>
        </div>

        <button type="submit" class="btn btn-primary">Register</button>
    </form>
    <#if success??>
        <div class="alert alert-success">
            Registration successful! Please check your email to confirm your account.
        </div>
    </#if>

    <p class="text-center">Already have an account? <a href="/login">Login here</a></p>
</div>
</body>
</html>