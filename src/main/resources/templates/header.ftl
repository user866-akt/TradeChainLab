<nav class="navbar">
    <div class="nav-container">
        <div class="nav-brand">
            <span class="brand-icon">₿</span>
            <span class="brand-text">TradeChainLab</span>
        </div>
        <div class="nav-links">
            <a href="/" class="nav-link <#if active?? && active == 'home'>active</#if>">Home</a>
            <#if user?? && user.username??>
                <a href="/dashboard" class="nav-link <#if active?? && active == 'dashboard'>active</#if>">Dashboard</a>
                <a href="/wallets" class="nav-link <#if active?? && active == 'wallets'>active</#if>">Wallets</a>
                <a href="/orders" class="nav-link <#if active?? && active == 'orders'>active</#if>">Exchange</a>
                <a href="/deals" class="nav-link <#if active?? && active == 'deals'>active</#if>">Deals</a>
                <a href="/chart" class="nav-link <#if active?? && active == 'chart'>active</#if>">Chart</a>
                <a href="/history" class="nav-link <#if active?? && active == 'history'>active</#if>">History</a>
            </#if>
        </div>
        <div class="nav-buttons" style="display: flex; align-items: center; gap: 12px;">
            <#if user?? && user.username??>
                <div class="user-menu" style="display: flex; align-items: center; gap: 16px;">
                    <a href="/profile" style="display: flex; align-items: center; gap: 8px; text-decoration: none;">
                        <span style="font-size: 20px;">👤</span>
                        <span style="color: var(--white); font-weight: 500;">${user.username}</span>
                    </a>
                    <form action="/logout" method="post" style="margin: 0;">
                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                        <button type="submit" class="btn-outline" style="padding: 10px 20px; font-size: 14px; cursor: pointer; background: transparent; color: var(--white); border: 2px solid var(--accent); border-radius: 40px; font-weight: 600; transition: var(--transition);">Logout</button>
                    </form>
                </div>
            <#else>
                <a href="/login" style="padding: 10px 20px; font-size: 14px; cursor: pointer; background: transparent; color: var(--white); border: 2px solid var(--accent); border-radius: 40px; font-weight: 600; text-decoration: none; transition: var(--transition);">Sign In</a>
                <a href="/login?register" style="padding: 10px 20px; font-size: 14px; cursor: pointer; background: var(--accent); color: var(--black); border: 2px solid var(--accent); border-radius: 40px; font-weight: 600; text-decoration: none; transition: var(--transition); box-shadow: 0 4px 12px rgba(252, 163, 17, 0.3);">Get Started</a>
            </#if>
        </div>
    </div>
</nav>