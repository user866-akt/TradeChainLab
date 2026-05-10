<#include "layout.ftl">
<@layout title="Charts">

    <style>
        .chart-page {
            height: calc(100vh - 80px);
            display: grid;
            grid-template-columns: 1fr 320px;
            gap: 16px;
            padding: 16px;
        }

        .chart-main {
            background: #131722;
            border-radius: var(--border-radius-lg);
            overflow: hidden;
        }

        #tv-container {
            width: 100%;
            height: 100%;
        }

        .sidebar {
            display: flex;
            flex-direction: column;
            gap: 16px;
        }

        .sidebar-block {
            background: rgba(255,255,255,0.05);
            border-radius: var(--border-radius-lg);
            padding: 16px;
        }

        .sidebar-title {
            font-weight: 600;
            margin-bottom: 12px;
        }

        .search-box {
            position: relative;
        }

        .search-results {
            position: absolute;
            top: 110%;
            width: 100%;
            background: #1a2235;
            border-radius: 12px;
            max-height: 300px;
            overflow-y: auto;
            display: none;
            z-index: 10;
        }

        .search-item {
            padding: 10px;
            cursor: pointer;
        }

        .search-item:hover {
            background: rgba(252,163,17,0.2);
        }

        .asset-item {
            padding: 10px;
            border-radius: 10px;
            cursor: pointer;
        }

        .asset-item:hover {
            background: rgba(252,163,17,0.1);
        }

        .asset-item.active {
            background: rgba(252,163,17,0.2);
        }
    </style>

    <div class="chart-page">

        <div class="chart-main">
            <div id="tv-container"></div>
        </div>

        <div class="sidebar">

            <div class="sidebar-block">
                <div class="sidebar-title">Search pair</div>

                <div class="search-box">
                    <input class="form-control" id="searchInput" placeholder="BTC/USDT, EUR/USD...">
                    <div id="searchResults" class="search-results"></div>
                </div>
            </div>

            <div class="sidebar-block">
                <div class="sidebar-title">Quick pairs</div>

                <div id="quickList">
                    <div class="asset-item" data-symbol="BINANCE:BTCUSDT">BTC/USDT</div>
                    <div class="asset-item" data-symbol="BINANCE:ETHUSDT">ETH/USDT</div>
                    <div class="asset-item" data-symbol="FX:EURUSD">EUR/USD</div>
                    <div class="asset-item" data-symbol="FX_IDC:USDRUB">USD/RUB</div>
                    <div class="asset-item" data-symbol="FX:USDJPY">USD/JPY</div>
                </div>
            </div>

        </div>
    </div>

    <script>
        let currentSymbol = "BINANCE:BTCUSDT";

        const allSymbols = [];

        const crypto = [
            <#list cryptoCurrencies as c>
            "${c.code}"<#if c_has_next>,</#if>
            </#list>
        ];

        for (let base of crypto) {
            for (let quote of crypto) {
                if (base !== quote) {
                    allSymbols.push({
                        label: base + "/" + quote,
                        symbol: "BINANCE:" + base + quote
                    });
                }
            }

            allSymbols.push({
                label: base + "/USDT",
                symbol: "BINANCE:" + base + "USDT"
            });
        }

        const fiat = [
            <#list fiatCurrencies as f>
            "${f.code}"<#if f_has_next>,</#if>
            </#list>
        ];

        const fiatSymbols = {
            "USD": { "EUR": "FX:EURUSD", "GBP": "FX:GBPUSD", "JPY": "FX:USDJPY", "CHF": "FX:USDCHF", "CAD": "FX:USDCAD", "AUD": "FX:AUDUSD", "NZD": "FX:NZDUSD", "RUB": "FX_IDC:USDRUB" },
            "EUR": { "USD": "FX:EURUSD", "GBP": "FX:EURGBP", "JPY": "FX:EURJPY", "CHF": "FX:EURCHF", "RUB": "FX_IDC:EURRUB" },
            "GBP": { "USD": "FX:GBPUSD", "EUR": "FX:EURGBP", "JPY": "FX:GBPJPY" },
            "JPY": { "USD": "FX:USDJPY", "EUR": "FX:EURJPY", "GBP": "FX:GBPJPY" },
            "RUB": { "USD": "FX_IDC:USDRUB", "EUR": "FX_IDC:EURRUB" }
        };

        for (let base of fiat) {
            for (let quote of fiat) {
                if (base !== quote) {
                    let symbol = null;
                    if (fiatSymbols[base] && fiatSymbols[base][quote]) {
                        symbol = fiatSymbols[base][quote];
                    }
                    else if (fiatSymbols[quote] && fiatSymbols[quote][base]) {
                        symbol = fiatSymbols[quote][base];
                    }
                    else {
                        symbol = "FX:" + base + quote;
                    }

                    if (symbol) {
                        allSymbols.push({
                            label: base + "/" + quote,
                            symbol: symbol
                        });
                    }
                }
            }
        }

        function loadWidget(symbol) {
            const container = document.getElementById("tv-container");
            container.innerHTML = "";

            const script = document.createElement("script");
            script.src = "https://s3.tradingview.com/external-embedding/embed-widget-advanced-chart.js";
            script.async = true;

            script.innerHTML = JSON.stringify({
                width: "100%",
                height: "100%",
                symbol: symbol,
                interval: "D",
                theme: "dark"
            });

            container.appendChild(script);

            currentSymbol = symbol;

            document.querySelectorAll(".asset-item").forEach(el => {
                el.classList.remove("active");
                if (el.dataset.symbol === symbol) {
                    el.classList.add("active");
                }
            });
        }

        function initSearch() {
            const input = document.getElementById("searchInput");
            const results = document.getElementById("searchResults");

            input.addEventListener("input", () => {
                const value = input.value.toLowerCase();

                if (!value) {
                    results.style.display = "none";
                    return;
                }

                results.innerHTML = "";

                const filtered = allSymbols
                    .filter(s => s.label.toLowerCase().includes(value))
                    .slice(0, 20);

                filtered.forEach(s => {
                    const el = document.createElement("div");
                    el.className = "search-item";
                    el.innerText = s.label;

                    el.onclick = () => {
                        loadWidget(s.symbol);
                        results.style.display = "none";
                        input.value = "";
                    };

                    results.appendChild(el);
                });

                results.style.display = "block";
            });
        }

        function initClicks() {
            document.querySelectorAll(".asset-item").forEach(el => {
                el.onclick = () => loadWidget(el.dataset.symbol);
            });
        }

        document.addEventListener("DOMContentLoaded", () => {
            loadWidget(currentSymbol);
            initSearch();
            initClicks();
        });
    </script>

</@layout>