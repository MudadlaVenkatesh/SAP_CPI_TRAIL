import com.sap.gateway.ip.core.customdev.util.Message

def Message processData(Message message) {

    String oldXml = message.getProperty("StoredPayload") ?: ""
    String newPayload = message.getBody(String) ?: ""

    String payloadType = "Payload"

    // Detect type
    if (newPayload.contains("ISA*") && newPayload.trim().startsWith("<")) {
        payloadType = "XML+EDI"
    } else if (newPayload.trim().startsWith("<")) {
        payloadType = "XML"
    } else if (newPayload.trim().startsWith("ISA")) {
        payloadType = "EDI"
    }

    String payloadNode = ""

    // =========================
    // XML ONLY
    // =========================
    if (payloadType == "XML") {

        payloadNode = """
<XMLPayload><![CDATA[
${newPayload}
]]></XMLPayload>
"""

    // =========================
    // EDI ONLY
    // =========================
    } else if (payloadType == "EDI") {

        payloadNode = """
<EDIPayload><![CDATA[
${newPayload}
]]></EDIPayload>
"""

    // =========================
    // XML + EDI
    // =========================
    } else if (payloadType == "XML+EDI") {

        int ediIndex = newPayload.indexOf("ISA*")

        String xmlPart = newPayload.substring(0, ediIndex).trim()
        String ediPart = newPayload.substring(ediIndex).trim()

        payloadNode = """
<XMLPayload><![CDATA[
${xmlPart}
]]></XMLPayload>

<EDIPayload><![CDATA[
${ediPart}
]]></EDIPayload>
"""
    }

    // =========================
    // Build Message
    // =========================
    String currentMessage = """
<Message>
    <Type>${payloadType}</Type>
    ${payloadNode}
</Message>
"""

    String result

    if (oldXml?.trim()) {
        result = oldXml.replace("</Messages>", "")
        result += currentMessage
        result += "\n</Messages>"
    } else {
        result = """<Messages>
${currentMessage}
</Messages>"""
    }

    message.setBody(result)

    return message
}