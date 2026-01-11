package DashBoard;

import Manager.FleetManager;
import Vehicles.AirVehicle;
import Vehicles.Vehicle;
import Vehicles.WaterVehicle;
import interfaces.FuelConsumable;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.HashMap;
import java.util.Map;

public class HighwayManagerWindow extends JFrame implements ActionListener {

    private FleetManager manager;
    private DefaultTableModel model;
    private JButton startBtn, pauseBtn, resumeBtn, stopBtn, refuelBtn;
    private JLabel distanceLabel;
    private Map<String, Double> initialMileageMap = new HashMap<>();



    public HighwayManagerWindow(FleetManager manager){
        this.manager = manager;
        setTitle("Highway Manager");
        setSize(900,600);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        String[] columns = {"Type", "Id", "Model", "Speed", "Mileage", "Fuel", "Extra", "Status"};
        model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        table.setRowHeight(25);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0,0));
        add(new JScrollPane(table), BorderLayout.NORTH);

        distanceLabel  = new JLabel("Total Highway distance: 0.00km");
        distanceLabel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        distanceLabel.setFont(new Font("Consolas", Font.BOLD, 22));
        distanceLabel.setForeground(new Color(0, 0, 0, 219));
        add(distanceLabel, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new GridLayout(1,5,10,10));
        buttons.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        startBtn = new JButton("Start");
        pauseBtn = new JButton("Pause");
        resumeBtn = new JButton("Resume");
        stopBtn = new JButton("Stop");
        refuelBtn = new JButton("Refuel");

        for (JButton b : new JButton[]{startBtn,pauseBtn,resumeBtn,stopBtn,refuelBtn}){
            b.setBackground(new Color(255, 180, 52));
            b.addActionListener(this);
            buttons.add(b);
        }

        add(buttons, BorderLayout.SOUTH);

        refreshTable();
        setVisible(true);
    }
    @Override
    public void actionPerformed(ActionEvent e){
        Object source = e.getSource();

        if (source == startBtn){
            manager.startJourney();
        }

        else if ( source == pauseBtn){
            manager.pauseVehicles();
        }

        else if ( source == stopBtn){
            manager.stopVehicles();
        }

        else if ( source == resumeBtn){
            manager.resumeVehicles();
        }

        else if ( source == refuelBtn){
            RefuelPanel();
        }
    }

    private void RefuelPanel() {
        Double amt =  Double.parseDouble(JOptionPane.showInputDialog("Fuel Amount:"));
        manager.refuelAll(amt);
    }

    private void refreshTable() {
        Timer timer = new Timer(200, e -> refreshVehicles()); // refresh every 200ms
        timer.start();
    }

    private void refreshVehicles() {
        double distance = 0;
        if (model.getRowCount() == 0) {
            for (Vehicle v : manager.getCurretFleet()) {

                initialMileageMap.put(v.getId(), v.getcurrentmileage());  // ← Save original value once

                String extra = "-";
                if (v instanceof AirVehicle air)     extra = String.format("%.0fm", air.getmaxaltitude());
                else if (v instanceof WaterVehicle w) extra = w.gethasSail() ? "Sail" : "NoSail";

                double fuel = (v instanceof FuelConsumable f) ? f.getfuellevel() : 0;

                model.addRow(new Object[]{
                        v.getClass().getSimpleName(),
                        v.getId(),
                        v.getmodel(),
                        v.getmaxspeed(),
                        String.format("%.2f", v.getcurrentmileage()),
                        String.format("%.2f", fuel),
                        extra,
                        v.getStatus()
                });
            }
            return;
        }

        int row = 0;
        for (Vehicle v : manager.getCurretFleet()) {

            double fuel = (v instanceof FuelConsumable f) ? f.getfuellevel() : 0;

            model.setValueAt(String.format("%.1f", v.getcurrentmileage()), row, 4);
            model.setValueAt(String.format("%.2f", fuel), row, 5);
            model.setValueAt(v.getStatus(), row, 7);

            double start = initialMileageMap.get(v.getId());      // Stored at launch
            distance += (v.getcurrentmileage() - start);   // Only distance during simulation

            row++;
        }
        distanceLabel.setText(
                String.format("Distance Driven This Session: %.1f km", distance)
        );
    }

}
