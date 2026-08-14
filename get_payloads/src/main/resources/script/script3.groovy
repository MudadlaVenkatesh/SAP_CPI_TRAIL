import com.sap.gateway.ip.core.customdev.util.Message

def Message processData(Message message) {

    String guid = message.getProperty("GUID") ?: ""
    String iflow = message.getProperty("Iflowname") ?: ""
    String correlationId = message.getProperty("CorrId") ?: ""
    String payload = message.getBody(String) ?: ""

    String payloadType = "EDI"

    if (payload.trim().startsWith("<")) {
        payloadType = "XML"
    }

    StringBuilder xml = new StringBuilder()

    xml.append("<Record>\n")
    xml.append("    <IntegrationFlow>${iflow}</IntegrationFlow>\n")
    xml.append("    <MessageGuid>${guid}</MessageGuid>\n")
    xml.append("    <CorrelationId>${correlationId}</CorrelationId>\n")
    xml.append("    <PayloadType>${payloadType}</PayloadType>\n")
    xml.append("    <Payload><![CDATA[\n")
    xml.append(payload)
    xml.append("\n]]></Payload>\n")
    xml.append("</Record>")

    message.setBody(xml.toString())

    return message
}