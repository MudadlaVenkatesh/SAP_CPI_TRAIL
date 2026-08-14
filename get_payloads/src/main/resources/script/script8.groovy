import com.sap.gateway.ip.core.customdev.util.Message

def Message processData(Message message) {

    def body = message.getBody(String)

    // Remove only CDATA wrappers (do NOT parse XML)
    body = body.replaceAll("<!\\[CDATA\\[", "")
               .replaceAll("\\]\\]>", "")

    message.setBody(body)
    return message
}