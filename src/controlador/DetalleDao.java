/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;


import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.*;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

public class DetalleDao {



    Conexion cn = new Conexion();

    public void exportarVentasAExcel() {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Ventas del Día");

        // --- Estilos ---
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        CellStyle ventaStyle = workbook.createCellStyle();
        Font ventaFont = workbook.createFont();
        ventaFont.setBold(true);
        ventaFont.setColor(IndexedColors.BLUE.getIndex());
        ventaStyle.setFont(ventaFont);

        CellStyle granTotalStyle = workbook.createCellStyle();
        Font granTotalFont = workbook.createFont();
        granTotalFont.setBold(true);
        granTotalFont.setFontHeightInPoints((short) 12);
        granTotalStyle.setFont(granTotalFont);
        
        int rowNum = 0;
        double granTotal = 0;

        // Consulta SQL única y optimizada
        String sql = "SELECT v.id AS venta_id, v.fecha, c.nombre AS cliente_nombre, v.total AS venta_total, "
                   + "p.nombre AS producto_nombre, d.cantidad, d.precio "
                   + "FROM ventas v "
                   + "INNER JOIN clientes c ON v.cliente = c.id "
                   + "INNER JOIN detalle d ON v.id = d.id_venta "
                   + "INNER JOIN productos p ON d.id_pro = p.id "
                   + "WHERE DATE(v.fecha) = ? "
                   + "ORDER BY v.id";

        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            
            String fechaActual = java.time.LocalDate.now().toString();
            ps.setString(1, fechaActual);

            try (ResultSet rs = ps.executeQuery()) {
                int idVentaActual = -1;

                while (rs.next()) {
                    int idVentaLeida = rs.getInt("venta_id");

                    // Si es una nueva venta, escribimos su cabecera
                    if (idVentaLeida != idVentaActual) {
                        idVentaActual = idVentaLeida;
                        
                        if (rowNum > 0) { // Espacio entre ventas
                            rowNum++;
                        }

                        // Acumular para el gran total
                        granTotal += rs.getDouble("venta_total");

                        // Fila de la venta
                        Row ventaRow = sheet.createRow(rowNum++);
                        Cell c0 = ventaRow.createCell(0);
                        c0.setCellValue("ID Venta: " + idVentaActual + "   Fecha: " + rs.getString("fecha") + "   Cliente: " + rs.getString("cliente_nombre"));
                        c0.setCellStyle(ventaStyle);

                        // Encabezado de los detalles
                        Row headerRow = sheet.createRow(rowNum++);
                        String[] headers = {"Producto", "Cantidad", "Precio Unitario", "Subtotal"};
                        for (int i = 0; i < headers.length; i++) {
                            Cell cell = headerRow.createCell(i + 1); // Indentado
                            cell.setCellValue(headers[i]);
                            cell.setCellStyle(headerStyle);
                        }
                    }

                    // Escribir la fila del detalle del producto
                    Row row = sheet.createRow(rowNum++);
                    int cantidad = rs.getInt("cantidad");
                    double precio = rs.getDouble("precio");
                    
                    row.createCell(1).setCellValue(rs.getString("producto_nombre"));
                    row.createCell(2).setCellValue(cantidad);
                    row.createCell(3).setCellValue(precio);
                    row.createCell(4).setCellValue(cantidad * precio);
                }
            }

            // --- Final del Reporte ---
            if (rowNum > 0) {
                rowNum++; // Espacio antes del total
                Row granTotalRow = sheet.createRow(rowNum++);
                granTotalRow.createCell(3).setCellValue("GRAN TOTAL:");
                granTotalRow.getCell(3).setCellStyle(granTotalStyle);
                granTotalRow.createCell(4).setCellValue(granTotal);
                granTotalRow.getCell(4).setCellStyle(granTotalStyle);
            }

            for (int i = 0; i < 5; i++) {
                sheet.autoSizeColumn(i);
            }

            // --- Guardar Archivo ---
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Guardar Reporte de Ventas del Día");
            fileChooser.setSelectedFile(new File("VentasDelDia.xlsx"));
            fileChooser.setFileFilter(new FileNameExtensionFilter("Archivos Excel (*.xlsx)", "xlsx"));

            if (fileChooser.showSaveDialog(null) == JFileChooser.APPROVE_OPTION) {
                File fileToSave = fileChooser.getSelectedFile();
                if (!fileToSave.getName().toLowerCase().endsWith(".xlsx")) {
                    fileToSave = new File(fileToSave.getAbsolutePath() + ".xlsx");
                }

                try (FileOutputStream fileOut = new FileOutputStream(fileToSave)) {
                    workbook.write(fileOut);
                    workbook.close();
                    System.out.println("Archivo Excel generado correctamente!");
                } catch (IOException ex) {
                    ex.printStackTrace();
                    System.out.println("Error al guardar el archivo Excel: " + ex.getMessage());
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Error en la base de datos: " + e.getMessage());
        }
    }
}
