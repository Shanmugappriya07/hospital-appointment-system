package com.hospital.soap;

import com.hospital.model.Appointment;
import com.hospital.service.AppointmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

@Endpoint
public class AppointmentEndpoint {

    private static final String NAMESPACE_URI = "http://hospital.com/appointments";

    @Autowired
    private AppointmentService appointmentService;

    /**
     * SOAP Operation: BookAppointment
     */
    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "BookAppointmentRequest")
    @ResponsePayload
    public Element bookAppointment(@RequestPayload Element request) throws Exception {
        String patientName     = getTextContent(request, "patientName");
        String doctorName      = getTextContent(request, "doctorName");
        String appointmentDate = getTextContent(request, "appointmentDate");
        String department      = getTextContent(request, "department");

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.newDocument();

        Element response = doc.createElementNS(NAMESPACE_URI, "BookAppointmentResponse");
        doc.appendChild(response);

        try {
            Appointment appointment = appointmentService.bookAppointment(
                    patientName, doctorName, appointmentDate, department);

            appendElement(doc, response, "appointmentId",
                    String.valueOf(appointment.getAppointmentId()));
            appendElement(doc, response, "status", appointment.getStatus());
            appendElement(doc, response, "message",
                    "Appointment booked successfully for " + patientName +
                    " with " + doctorName + " on " + appointmentDate);

        } catch (IllegalArgumentException | IllegalStateException e) {
            appendElement(doc, response, "appointmentId", "-1");
            appendElement(doc, response, "status", "error");
            appendElement(doc, response, "message", e.getMessage());
        }

        return response;
    }

    /**
     * SOAP Operation: GetAppointmentDetails
     */
    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "GetAppointmentDetailsRequest")
    @ResponsePayload
    public Element getAppointmentDetails(@RequestPayload Element request) throws Exception {
        String idStr = getTextContent(request, "appointmentId");
        Long id = Long.parseLong(idStr);

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.newDocument();

        Element response = doc.createElementNS(NAMESPACE_URI, "GetAppointmentDetailsResponse");
        doc.appendChild(response);

        try {
            Appointment appointment = appointmentService.getAppointmentById(id);

            appendElement(doc, response, "appointmentId",
                    String.valueOf(appointment.getAppointmentId()));
            appendElement(doc, response, "patientName",   appointment.getPatientName());
            appendElement(doc, response, "doctorName",    appointment.getDoctorName());
            appendElement(doc, response, "appointmentDate", appointment.getAppointmentDate());
            appendElement(doc, response, "department",    appointment.getDepartment());
            appendElement(doc, response, "status",        appointment.getStatus());

        } catch (RuntimeException e) {
            // Return a fault-like response
            appendElement(doc, response, "appointmentId", "-1");
            appendElement(doc, response, "patientName",   "NOT FOUND");
            appendElement(doc, response, "doctorName",    "NOT FOUND");
            appendElement(doc, response, "appointmentDate", "NOT FOUND");
            appendElement(doc, response, "department",    "NOT FOUND");
            appendElement(doc, response, "status",        "error: " + e.getMessage());
        }

        return response;
    }

    // ---- Helper methods ----

    private String getTextContent(Element parent, String tagName) {
        var elements = parent.getElementsByTagNameNS(NAMESPACE_URI, tagName);
        if (elements.getLength() == 0) {
            elements = parent.getElementsByTagName(tagName);
        }
        if (elements.getLength() > 0) {
            return elements.item(0).getTextContent();
        }
        return "";
    }

    private void appendElement(Document doc, Element parent, String tagName, String value) {
        Element el = doc.createElementNS(NAMESPACE_URI, tagName);
        el.setTextContent(value);
        parent.appendChild(el);
    }
}
