package edu.upb.chatupb_v2.bl.db;

import edu.upb.chatupb_v2.bl.message.Contact;
import java.util.List;

public interface IContactDao {
    void createTable();
    void addOrUpdateContact(String ip, String nombre);
    List<Contact> getContacts();
    String getContactNameByIp(String ip);
}