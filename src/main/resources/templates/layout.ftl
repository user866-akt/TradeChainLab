<#assign months = ["Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"]>

<#macro formatDateTime dateTime>
    <#if dateTime??>
        ${months[dateTime.monthValue - 1]} ${dateTime.dayOfMonth}, ${dateTime.hour?string("00")}:${dateTime.minute?string("00")}
    <#else>
        N/A
    </#if>
</#macro>

<#macro formatDate dateTime>
    <#if dateTime??>
        ${months[dateTime.monthValue - 1]} ${dateTime.dayOfMonth}, ${dateTime.year}
    <#else>
        N/A
    </#if>
</#macro>

<#macro layout title="TradeChainLab">
    <!DOCTYPE html>
    <html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>${title} - TradeChainLab</title>
        <link rel="stylesheet" href="/css/style.css">
        <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700;800&display=swap" rel="stylesheet">
    </head>
    <body>
    <#include "header.ftl">

    <main>
        <#nested>
    </main>

    <#include "footer.ftl">
    </body>
    </html>
</#macro>