import com.sap.gateway.ip.core.customdev.util.Message
import groovy.xml.MarkupBuilder

def Message processData(Message message) {

    String body = message.getBody(String)

    def lines = body.readLines()

    StringWriter writer = new StringWriter()
    MarkupBuilder xml = new MarkupBuilder(writer)

    xml.Messages {

        boolean header = true

        lines.each { line ->

            if(header){
                header = false
                return
            }

            if(line.trim().isEmpty())
                return

            // Split into first 5 columns
            String[] cols = line.split(",",5)

            if(cols.size() < 5)
                return

            def iflow = cols[0].replace("\"","").trim()
            def guid = cols[1].replace("\"","").trim()
            def corr = cols[2].replace("\"","").trim()
            def attach = cols[3].replace("\"","").trim()

            def payload = cols[4]

            if(payload.startsWith("\""))
                payload = payload.substring(1)

            if(payload.endsWith("\""))
                payload = payload.substring(0,payload.length()-1)

            Message {

                IntegrationFlow(iflow)
                MessageGuid(guid)
                CorrelationId(corr)
                AttachmentId(attach)

                Payload(payload)
            }

        }

    }

    message.setBody(writer.toString())

    return message

}