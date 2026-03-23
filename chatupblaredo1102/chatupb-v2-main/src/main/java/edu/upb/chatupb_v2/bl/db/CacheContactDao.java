package edu.upb.chatupb_v2.bl.db;

import edu.upb.chatupb_v2.bl.message.Contact;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class CacheContactDao implements IContactDao {

    // El objeto real al que estamos decorando (ContactDao)
    private final IContactDao dbDao;

    // Caché en memoria (Diccionario ultra rápido para buscar por IP)
    private final Map<String, String> nameCache;

    // Caché en memoria para la lista completa de contactos
    private List<Contact> listCache;

    // Bandera para saber si alguien nuevo se agregó y debemos recargar la lista
    private boolean isListCacheValid;

    public CacheContactDao(IContactDao dbDao) {
        this.dbDao = dbDao;
        this.nameCache = new ConcurrentHashMap<>();
        this.listCache = new CopyOnWriteArrayList<>();
        this.isListCacheValid = false;
    }

    @Override
    public void createTable() {
        dbDao.createTable();
    }

    @Override
    public void addOrUpdateContact(String ip, String nombre) {
        // 1. Guardar en Base de Datos Real
        dbDao.addOrUpdateContact(ip, nombre);

        // 2. Actualizar nuestro Caché de memoria inmediatamente
        nameCache.put(ip, nombre);
        isListCacheValid = false; // Invalidamos la lista para que se refresque después
    }

    @Override
    public List<Contact> getContacts() {
        // Si el caché no es válido, vamos a la base de datos a buscar
        if (!isListCacheValid) {
            List<Contact> dbContacts = dbDao.getContacts();

            listCache.clear();
            listCache.addAll(dbContacts);

            // Llenamos el diccionario por IP para aprovechar el viaje
            for (Contact c : dbContacts) {
                nameCache.put(c.getIp(), c.getNombre());
            }

            isListCacheValid = true;
            System.out.println("Caché recargado desde la Base de Datos SQLite.");
        } else {
            System.out.println("Retornando contactos desde el Caché RAM (Ultra rápido).");
        }

        return listCache;
    }

    @Override
    public String getContactNameByIp(String ip) {
        // 1. Buscamos en la memoria RAM
        if (nameCache.containsKey(ip)) {
            return nameCache.get(ip);
        }

        // 2. Si no estaba, recién bajamos a la Base de Datos
        String nombreReal = dbDao.getContactNameByIp(ip);

        // 3. Lo guardamos en RAM para que la próxima vez sea instantáneo
        if (nombreReal != null) {
            nameCache.put(ip, nombreReal);
        }

        return nombreReal;
    }
}