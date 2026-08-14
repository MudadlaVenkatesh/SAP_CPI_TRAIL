import com.sap.gateway.ip.core.customdev.util.Message

def Message processData(Message message) {

    def body = message.getBody(String)

    def records = body.split("</Record>")

    def html = new StringBuilder()

    html.append("<html><body>")
    html.append("<h3>CPI Message Report</h3>")
    html.append("<table border='1' cellpadding='5' cellspacing='0' style='border-collapse:collapse;width:100%'>")

    html.append("<tr style='background:#d9d9d9'>")
    html.append("<th>IFlow</th>")
    html.append("<th>MessageId</th>")
    html.append("<th>CorrelationId</th>")
    html.append("<th>XML Payload</th>")
    html.append("<th>EDI Payload</th>")
    html.append("</tr>")

    records.each { rec ->

        if (!rec.contains("<Record")) {
            return
        }

        def iflow = ""
        def msgId = ""
        def corrId = ""
        def xmlPayload = ""
        def ediPayload = ""

        def m

        m = rec =~ /<IntegrationFlow>([\s\S]*?)<\/IntegrationFlow>/
        if (m.find()) {
            iflow = m.group(1).trim()
        }

        m = rec =~ /<MessageGuid>([\s\S]*?)<\/MessageGuid>/
        if (m.find()) {
            msgId = m.group(1).trim()
        }

        m = rec =~ /<CorrelationId>([\s\S]*?)<\/CorrelationId>/
        if (m.find()) {
            corrId = m.group(1).trim()
        }

        m = rec =~ /<XMLPayload>([\s\S]*?)<\/XMLPayload>/
        if (m.find()) {
            xmlPayload = m.group(1).trim()

            // Remove XML declaration only
            xmlPayload = xmlPayload.replaceFirst(/<\?xml[^>]*\?>\s*/, "")
        }

        m = rec =~ /<EDIPayload>([\s\S]*?)<\/EDIPayload>/
        if (m.find()) {
            ediPayload = m.group(1).trim()
        }

        // Escape only for HTML display
        def xmlDisplay = xmlPayload
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")

        def ediDisplay = ediPayload
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")

        html.append("<tr>")
        html.append("<td>${iflow}</td>")
        html.append("<td>${msgId}</td>")
        html.append("<td>${corrId}</td>")
        html.append("<td><pre style='white-space:pre-wrap;font-family:Courier New;font-size:12px'>${xmlDisplay}</pre></td>")
        html.append("<td><pre style='white-space:pre-wrap;font-family:Courier New;font-size:12px'>${ediDisplay}</pre></td>")
        html.append("</tr>")
    }

    html.append("</table>")
    html.append("</body></html>")

    message.setBody(html.toString())
    message.setHeader("Content-Type", "text/html")

    return message
}