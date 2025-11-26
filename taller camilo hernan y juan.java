import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.ArrayList;
import java.util.Scanner;

public class AgendaAmigos extends JFrame {
    
    // Componentes de la Interfaz
    private JTextField txtNombre, txtNumero;
    private JTextArea areaResultados;
    private final String NOMBRE_ARCHIVO = "friendsContact.txt";

    public AgendaAmigos() {
        setTitle("CRUD Contactos - Actividad 5");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Panel Superior: Entradas
        JPanel panelEntrada = new JPanel(new GridLayout(3, 2, 5, 5));
        panelEntrada.setBorder(BorderFactory.createTitledBorder("Datos del Contacto"));
        
        panelEntrada.add(new JLabel("Nombre:"));
        txtNombre = new JTextField();
        panelEntrada.add(txtNombre);
        
        panelEntrada.add(new JLabel("Número:"));
        txtNumero = new JTextField();
        panelEntrada.add(txtNumero);

        // Panel Botones (CRUD)
        JPanel panelBotones = new JPanel(new FlowLayout());
        JButton btnCreate = new JButton("Create");
        JButton btnRead = new JButton("Read");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");

        // Estilizar botones
        btnCreate.setBackground(new Color(144, 238, 144)); // Verde claro
        btnDelete.setBackground(new Color(255, 182, 193)); // Rojo claro

        panelBotones.add(btnCreate);
        panelBotones.add(btnRead);
        panelBotones.add(btnUpdate);
        panelBotones.add(btnDelete);

        // Área de Resultados
        areaResultados = new JTextArea();
        areaResultados.setEditable(false);
        JScrollPane scroll = new JScrollPane(areaResultados);
        scroll.setBorder(BorderFactory.createTitledBorder("Resultados / Log"));

        // Agregar paneles a la ventana
        add(panelEntrada, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);

        // --- LÓGICA DE LOS BOTONES ---

        // 1. CREATE (Crear)
        btnCreate.addActionListener(e -> {
            try {
                String newName = txtNombre.getText();
                String newNumber = txtNumero.getText();
                
                if(newName.isEmpty() || newNumber.isEmpty()) {
                    areaResultados.setText("Error: Debes ingresar nombre y número.");
                    return;
                }

                File file = new File(NOMBRE_ARCHIVO);
                if (!file.exists()) file.createNewFile();

                // Verificar si ya existe
                if (buscarEnArchivo(newName) != null) {
                    areaResultados.setText("El contacto '" + newName + "' ya existe.");
                } else {
                    // Escribir en el archivo
                    RandomAccessFile raf = new RandomAccessFile(file, "rw");
                    raf.seek(raf.length()); // Ir al final
                    raf.writeBytes(newName + "!" + newNumber + System.lineSeparator());
                    raf.close();
                    areaResultados.setText("Éxito: Contacto creado.\n" + newName + " - " + newNumber);
                    limpiarCampos();
                }
            } catch (IOException ex) {
                areaResultados.setText("Error IO: " + ex.getMessage());
            }
        });

        // 2. READ (Leer/Buscar)
        btnRead.addActionListener(e -> {
            String searchName = txtNombre.getText();
            if(searchName.isEmpty()) {
                areaResultados.setText("Error: Ingresa un nombre para buscar.");
                return;
            }
            String resultado = buscarEnArchivo(searchName);
            if (resultado != null) {
                String[] partes = resultado.split("!");
                txtNumero.setText(partes[1]); // Mostrar el número encontrado
                areaResultados.setText("Contacto encontrado:\nNombre: " + partes[0] + "\nNúmero: " + partes[1]);
            } else {
                areaResultados.setText("Contacto no encontrado.");
                txtNumero.setText("");
            }
        });

        // 3. UPDATE (Actualizar)
        btnUpdate.addActionListener(e -> {
            String nameToUpdate = txtNombre.getText();
            String newNumber = txtNumero.getText();
            
            if(nameToUpdate.isEmpty() || newNumber.isEmpty()) {
                areaResultados.setText("Error: Ingresa nombre y el nuevo número.");
                return;
            }
            
            if (actualizarOeliminar(nameToUpdate, newNumber, false)) {
                areaResultados.setText("Éxito: Contacto actualizado.");
            } else {
                areaResultados.setText("Error: No se encontró el contacto para actualizar.");
            }
        });

        // 4. DELETE (Eliminar)
        btnDelete.addActionListener(e -> {
            String nameToDelete = txtNombre.getText();
             if(nameToDelete.isEmpty()) {
                areaResultados.setText("Error: Ingresa el nombre a eliminar.");
                return;
            }
            
            if (actualizarOeliminar(nameToDelete, "", true)) {
                areaResultados.setText("Éxito: Contacto eliminado.");
                limpiarCampos();
            } else {
                areaResultados.setText("Error: No se encontró el contacto para eliminar.");
            }
        });
    }

    // Método auxiliar para buscar
    private String buscarEnArchivo(String name) {
        try {
            File file = new File(NOMBRE_ARCHIVO);
            if (!file.exists()) return null;
            
            RandomAccessFile raf = new RandomAccessFile(file, "r");
            String line;
            while ((line = raf.readLine()) != null) {
                String[] partes = line.split("!");
                if (partes.length >= 2 && partes[0].trim().equals(name.trim())) {
                    raf.close();
                    return line;
                }
            }
            raf.close();
        } catch (IOException ex) { return null; }
        return null;
    }

    // Método auxiliar para Actualizar o Eliminar (Reescribe el archivo temporalmente)
    private boolean actualizarOeliminar(String nameKey, String newNumber, boolean delete) {
        boolean encontrado = false;
        try {
            File file = new File(NOMBRE_ARCHIVO);
            if (!file.exists()) return false;
            
            File tempFile = new File("temp.txt");
            RandomAccessFile raf = new RandomAccessFile(file, "r");
            RandomAccessFile tempRaf = new RandomAccessFile(tempFile, "rw");
            
            String line;
            while ((line = raf.readLine()) != null) {
                String[] partes = line.split("!");
                if (partes.length >= 2 && partes[0].trim().equals(nameKey.trim())) {
                    encontrado = true;
                    if (!delete) {
                        // Si es update, escribimos la línea modificada
                        tempRaf.writeBytes(nameKey + "!" + newNumber + System.lineSeparator());
                    }
                    // Si es delete, simplemente no escribimos la línea (se borra)
                } else {
                    // Copiar línea tal cual
                    tempRaf.writeBytes(line + System.lineSeparator());
                }
            }
            
            raf.close();
            tempRaf.close();
            
            // Reemplazar archivo original
            if (file.delete()) {
                tempFile.renameTo(file);
            }
            
        } catch (IOException ex) { return false; }
        return encontrado;
    }

    private void limpiarCampos() {
        txtNombre.setText("");
        txtNumero.setText("");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new AgendaAmigos().setVisible(true);
        });
    }
}