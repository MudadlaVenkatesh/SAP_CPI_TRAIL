import com.sap.gateway.ip.core.customdev.util.Message
import groovy.util.XmlSlurper
import groovy.xml.MarkupBuilder

def Message processData(Message message) {

    def body = message.getBody(String)
    def xml = new XmlSlurper().parseText(body)

    Map<String, Map> grouped = [:]

    xml.Attachment.each { att ->

        String msgGuid = att.MessageGuid.text()

        if (!grouped.containsKey(msgGuid)) {
            grouped[msgGuid] = [
                messageGuid : msgGuid,
                attachments : []
            ]
        }

        grouped[msgGuid].attachments << [
            id   : att.Id.text(),
            name : att.Name.text()
        ]
    }

    def writer = new StringWriter()
    def builder = new MarkupBuilder(writer)

    builder.Messages {

        grouped.values().each { rec ->

            Message {

                MessageGuid(rec.messageGuid)

                rec.attachments.each { a ->
                    Id(a.id)
                }

                rec.attachments.each { a ->
                    Name(a.name)
                }
            }
        }
    }

    message.setBody(writer.toString())

    return message
}