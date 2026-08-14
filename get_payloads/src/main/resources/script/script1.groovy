import com.sap.gateway.ip.core.customdev.util.Message
import groovy.xml.*

def Message processData(Message message) {

    def body = message.getBody(String)
    def xml = new XmlSlurper(false, false).parseText(body)

    def writer = new StringWriter()
    def builder = new MarkupBuilder(writer)

    builder.Attachments {

        xml.entry.each { entry ->

            Attachment {

                Id(entry.properties.Id.text())
                MessageGuid(entry.properties.MessageGuid.text())
                TimeStamp(entry.properties.TimeStamp.text())
                Name(entry.properties.Name.text())
                ContentType(entry.properties.ContentType.text())
                PayloadSize(entry.properties.PayloadSize.text())
            }
        }
    }

    message.setBody(writer.toString())

    return message
}