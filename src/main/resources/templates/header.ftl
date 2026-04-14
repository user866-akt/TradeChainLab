<#macro header>
    <nav class="navbar glass">
        <div class="nav-container">
            <div class="nav-brand">
                <span class="brand-icon">₿</span>
                <span class="brand-text">TradeChainLab</span>
            </div>
            <div class="nav-links">
                <a href="/" class="nav-link <#if active?? && active == 'home'>active</#if>">Home</a>
                <#if user??>
                    <a href="/wallets" class="nav-link <#if active?? && active == 'wallets'>active</#if>">My Wallets</a>
                    <a href="/deposit/new" class="nav-link <#if active?? && active == 'deposit'>active</#if>">Deposit</a>
                    <a href="/deposit/history" class="nav-link <#if active?? && active == 'history'>active</#if>">History</a>
                </#if>
            </div>
            <div class="nav-buttons">
                <#if user??>
                    <div class="user-menu">
                        <span class="user-avatar">👋</span>
                        <span class="user-name">${user.username}</span>
                        <a href="/logout" class="btn-glass">Logout</a>
                    </div>
                <#else>
                    <a href="/login" class="btn-glass">Sign In</a>
                    <a href="/login?register" class="btn-primary">Get Started</a>
                </#if>
            </div>
        </div>
    </nav>
</#macro>