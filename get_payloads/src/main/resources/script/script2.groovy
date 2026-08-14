import com.sap.gateway.ip.core.customdev.util.Message
import groovy.util.XmlSlurper
import groovy.xml.MarkupBuilder

def Message processData(Message message) {

    def body = message.getBody(String)
    def feed = new XmlSlurper(false, false).parseText(body)

    def writer = new StringWriter()
    def xml = new MarkupBuilder(writer)

    xml.Attachments {

        feed.entry.each { entry ->

            def props = entry.'**'.find {
                it.name().toString().contains('properties')
            }

            Attachment {

                Id(props.'**'.find { it.name().toString().contains('Id') }?.text())
                MessageGuid(props.'**'.find { it.name().toString().contains('MessageGuid') }?.text())
                TimeStamp(props.'**'.find { it.name().toString().contains('TimeStamp') }?.text())
                Name(props.'**'.find { it.name().toString().contains('Name') }?.text())
                ContentType(props.'**'.find { it.name().toString().contains('ContentType') }?.text())
                PayloadSize(props.'**'.find { it.name().toString().contains('PayloadSize') }?.text())
            }
        }
    }

    message.setBody(writer.toString())
    return message
}