/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;


import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

public class DetalleDao {

    private Connection con;
    private PreparedStatement ps;
    private ResultSet rs;

    Conexion cn = new Conexion();

    public void exportarVentasAExcel() {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Ventas");

        int rowNum = 0;
        double granTotal = 0;

        // ===== Estilos básicos =====
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        CellStyle cellStyle = workbook.createCellStyle();
        cellStyle.setWrapText(true);

        CellStyle numberStyle = workbook.createCellStyle();
        numberStyle.setDataFormat(workbook.createDataFormat().getFormat("#,##0.00"));

        CellStyle totalStyle = workbook.createCellStyle();
        Font totalFont = workbook.createFont();
        totalFont.setBold(true);
        totalStyle.setFont(totalFont);
        totalStyle.setDataFormat(workbook.createDataFormat().getFormat("#,##0.00"));

        CellStyle ventaStyle = workbook.createCellStyle();
        Font ventaFont = workbook.createFont();
        ventaFont.setBold(true);
        ventaStyle.setFont(ventaFont);

        CellStyle granTotalStyle = workbook.createCellStyle();
        Font granTotalFont = workbook.createFont();
        granTotalFont.setBold(true);
        granTotalFont.setFontHeightInPoints((short) 12);
        granTotalStyle.setFont(granTotalFont);
        granTotalStyle.setDataFormat(workbook.createDataFormat().getFormat("#,##0.00"));

        // ===== Consulta Ventas =====
        String sqlVentas = "SELECT id, fecha, cliente, total FROM ventas WHERE DATE(fecha) = ? ORDER BY id";

        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sqlVentas);
            // Obtener la fecha actual en formato yyyy-MM-dd
            String fechaActual = java.time.LocalDate.now().toString();
            ps.setString(1, fechaActual);
            rs = ps.executeQuery();

            while (rs.next()) {
                int idVenta = rs.getInt("id");
                String fecha = rs.getString("fecha");
                String cliente = rs.getString("cliente");
                double total = rs.getDouble("total");

                granTotal += total;

                // Fila de la venta
                Row ventaRow = sheet.createRow(rowNum++);
                Cell c0 = ventaRow.createCell(0);
                c0.setCellValue("ID Venta: " + idVenta + "   Fecha: " + fecha + "   Cliente: " + cliente);
                c0.setCellStyle(ventaStyle);

                // Encabezado de detalle
                Row headerRow = sheet.createRow(rowNum++);
                String[] headers = {"Producto", "Cantidad", "Precio Unitario", "Subtotal"};
                for (int i = 0; i < headers.length; i++) {
                    Cell cell = headerRow.createCell(i + 1);
                    cell.setCellValue(headers[i]);
                    cell.setCellStyle(headerStyle);
                }

                // ===== Consulta Detalle de cada venta =====
                String sqlDetalle = "SELECT p.nombre AS producto, d.cantidad, d.precio "
                        + "FROM detalle d "
                        + "INNER JOIN productos p ON d.id_pro = p.id "
                        + "WHERE d.id_venta = ?";

                PreparedStatement psDetalle = con.prepareStatement(sqlDetalle);
                psDetalle.setInt(1, idVenta);
                ResultSet rsDetalle = psDetalle.executeQuery();

                while (rsDetalle.next()) {
                    Row row = sheet.createRow(rowNum++);

                    String producto = rsDetalle.getString("producto");
                    int cantidad = rsDetalle.getInt("cantidad");
                    double precio = rsDetalle.getDouble("precio");
                    double subtotal = cantidad * precio;

                    Cell prodCell = row.createCell(1);
                    prodCell.setCellValue(producto);
                    prodCell.setCellStyle(cellStyle);

                    Cell cantCell = row.createCell(2);
                    cantCell.setCellValue(cantidad);
                    cantCell.setCellStyle(numberStyle);

                    Cell precioCell = row.createCell(3);
                    precioCell.setCellValue(precio);
                    precioCell.setCellStyle(numberStyle);

                    Cell subCell = row.createCell(4);
                    subCell.setCellValue(subtotal);
                    subCell.setCellStyle(numberStyle);
                }

                // Total de la venta
                Row totalRow = sheet.createRow(rowNum++);
                Cell labelCell = totalRow.createCell(3);
                labelCell.setCellValue("TOTAL:");
                labelCell.setCellStyle(totalStyle);

                Cell totalCell = totalRow.createCell(4);
                totalCell.setCellValue(total);
                totalCell.setCellStyle(totalStyle);

                // Espacio entre ventas
                rowNum++;
            }

            // Gran total al final
            Row granTotalRow = sheet.createRow(rowNum++);
            Cell labelGran = granTotalRow.createCell(3);
            labelGran.setCellValue("GRAN TOTAL:");
            labelGran.setCellStyle(granTotalStyle);

            Cell valueGran = granTotalRow.createCell(4);
            valueGran.setCellValue(granTotal);
            valueGran.setCellStyle(granTotalStyle);

            for (int i = 0; i <= 7; i++) {
                sheet.autoSizeColumn(i);
            }

            // Guardar archivo
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Guardar Excel");
            fileChooser.setSelectedFile(new File("Ventas.xlsx"));
            fileChooser.setFileFilter(new FileNameExtensionFilter("Archivos Excel (*.xlsx)", "xlsx"));

            int userSelection = fileChooser.showSaveDialog(null);

            if (userSelection == JFileChooser.APPROVE_OPTION) {
                File fileToSave = fileChooser.getSelectedFile();
                if (!fileToSave.getName().toLowerCase().endsWith(".xlsx")) {
                    fileToSave = new File(fileToSave.getAbsolutePath() + ".xlsx");
                }

                try (FileOutputStream fileOut = new FileOutputStream(fileToSave)) {
                    workbook.write(fileOut);
                    workbook.close();
                    JOptionPane.showMessageDialog(null, "Archivo Excel generado correctamente!");
                } catch (IOException ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(null, "Error al generar Excel: " + ex.getMessage());
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error en la base de datos: " + e.getMessage());
        }
    }
}
