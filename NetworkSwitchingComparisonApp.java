import java.awt.*;
import java.util.Arrays;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class InteractiveSwitchingComparisonApp extends JFrame {

    private static final double DEFAULT_LINK_BANDWIDTH_BPS = 1_000_000.0;
    private static final double DEFAULT_PROPAGATION_DELAY_MS = 5.0;
    private static final double DEFAULT_CIRCUIT_SETUP_TIME_MS = 500.0;
    private static final int DEFAULT_DATA_SIZE_BITS = 10_000_000;
    private static final int DEFAULT_PACKET_SIZE_BITS = 10_000;
    private static final double DEFAULT_QUEUING_DELAY_MS = 10.0;
    private static final int DEFAULT_NUM_LINKS = 3;

    private final JTextField bandwidthField = new JTextField(String.valueOf((int)DEFAULT_LINK_BANDWIDTH_BPS));
    private final JTextField propDelayField = new JTextField(String.valueOf(DEFAULT_PROPAGATION_DELAY_MS));
    private final JTextField setupTimeField = new JTextField(String.valueOf(DEFAULT_CIRCUIT_SETUP_TIME_MS));
    private final JTextField dataSizeField = new JTextField(String.valueOf(DEFAULT_DATA_SIZE_BITS));
    private final JTextField packetSizeField = new JTextField(String.valueOf(DEFAULT_PACKET_SIZE_BITS));
    private final JTextField numLinksField = new JTextField(String.valueOf(DEFAULT_NUM_LINKS));
    private final JTextField queueDelayField = new JTextField(String.valueOf(DEFAULT_QUEUING_DELAY_MS));

    private final JTextArea outputArea = new JTextArea(12, 50);
    private final JLabel resultLabel = new JLabel("Enter parameters and click 'Run Simulation' to start.");

    private double linkBandwidthBPS;
    private double propagationDelayMs;
    private double circuitSetupTimeMs;
    private int dataSizeBits;
    private int packetSizeBits;
    private double queuingDelayMs;
    private int numLinks;
    private int numPackets;

    private final List<NetworkNode> networkPath = Arrays.asList(
        new NetworkNode("Source", 0.0),
        new NetworkNode("Router_A", 0.0),
        new NetworkNode("Router_B", 0.0),
        new NetworkNode("Destination", 0.0)
    );

    private static class NetworkNode {
        final String name;
        final double processingDelayMs;

        NetworkNode(String name, double delayMs) {
            this.name = name;
            this.processingDelayMs = delayMs;
        }
    }

    public InteractiveSwitchingComparisonApp() {
        super("Circuit vs. Packet Switching Simulator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        ((JComponent) getContentPane()).setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel inputPanel = createInputPanel();
        add(inputPanel, BorderLayout.NORTH);

        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        outputArea.setEditable(false);
        outputArea.setText("Detailed output will appear here after simulation.");
        JScrollPane scrollPane = new JScrollPane(outputArea);
        add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        JButton runButton = new JButton("Run Simulation");
        runButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        runButton.addActionListener(e -> runSimulation());

        resultLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        resultLabel.setHorizontalAlignment(SwingConstants.CENTER);

        bottomPanel.add(runButton, BorderLayout.NORTH);
        bottomPanel.add(resultLabel, BorderLayout.SOUTH);
        add(bottomPanel, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }

    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new GridLayout(4, 4, 10, 5));
        panel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.GRAY), "Simulation Parameters (Adjust Values)"));

        panel.add(new JLabel("Link Bandwidth (bps):"));
        panel.add(bandwidthField);
        panel.add(new JLabel("Prop. Delay/Link (ms):"));
        panel.add(propDelayField);

        panel.add(new JLabel("Circuit Setup Time (ms):"));
        panel.add(setupTimeField);
        panel.add(new JLabel("Queuing Delay/Node (ms):"));
        panel.add(queueDelayField);

        panel.add(new JLabel("Total Data Size (bits):"));
        panel.add(dataSizeField);
        panel.add(new JLabel("Packet Size (bits):"));
        panel.add(packetSizeField);

        panel.add(new JLabel("Number of Links:"));
        panel.add(numLinksField);
        panel.add(new JLabel(""));
        panel.add(new JLabel(""));

        return panel;
    }

    private boolean getParametersFromUI() {
        try {
            linkBandwidthBPS = Double.parseDouble(bandwidthField.getText());
            propagationDelayMs = Double.parseDouble(propDelayField.getText());
            circuitSetupTimeMs = Double.parseDouble(setupTimeField.getText());
            queuingDelayMs = Double.parseDouble(queueDelayField.getText());
            numLinks = Integer.parseInt(numLinksField.getText());

            dataSizeBits = Integer.parseInt(dataSizeField.getText());
            packetSizeBits = Integer.parseInt(packetSizeField.getText());

            if (dataSizeBits <= 0 || packetSizeBits <= 0 || linkBandwidthBPS <= 0 || numLinks <= 0) {
                 throw new IllegalArgumentException("All main parameters must be positive.");
            }
            if (dataSizeBits % packetSizeBits != 0) {
                 JOptionPane.showMessageDialog(this, "Data Size must be perfectly divisible by Packet Size.", "Input Error", JOptionPane.ERROR_MESSAGE);
                 return false;
            }

            numPackets = dataSizeBits / packetSizeBits;

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid number format in input fields.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return false;
        } catch (IllegalArgumentException e) {
             JOptionPane.showMessageDialog(this, e.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }

    private double calculateTransmissionDelayMs(int sizeBits) {
        return (sizeBits / linkBandwidthBPS) * 1000.0;
    }

    public double simulateCircuitSwitching() {

        double setupTime = circuitSetupTimeMs;

        double transmissionDelay = calculateTransmissionDelayMs(dataSizeBits);
        double totalPropagationDelay = propagationDelayMs * numLinks;

        double totalTime = setupTime + transmissionDelay + totalPropagationDelay;

        outputArea.append("\n---  Circuit Switching Simulation ---\n");
        outputArea.append(String.format("Data Size: %d bits | Data Transmission Delay: %.2f ms%n",
            dataSizeBits, transmissionDelay));
        outputArea.append(String.format("Circuit Setup Time (Fixed): %.2f ms%n", setupTime));
        outputArea.append(String.format("Total Propagation Delay (%d links): %.2f ms%n",
            numLinks, totalPropagationDelay));
        outputArea.append(String.format("TOTAL CIRCUIT TIME: %.2f ms%n", totalTime));
        return totalTime;
    }

    public double simulatePacketSwitching() {

        double packetTransmissionDelay = calculateTransmissionDelayMs(packetSizeBits);

        double singleHopDelay = packetTransmissionDelay + propagationDelayMs + queuingDelayMs;

        double firstPacketTime = numLinks * singleHopDelay;

        double pipelineTime = (numPackets - 1) * packetTransmissionDelay;

        double totalTime = firstPacketTime + pipelineTime;

        outputArea.append("\n---  Packet Switching Simulation ---\n");
        outputArea.append(String.format("Total Packets: %d | Packet Size: %d bits%n",
            numPackets, packetSizeBits));
        outputArea.append(String.format("Single Packet Tx Delay: %.4f ms%n", packetTransmissionDelay));
        outputArea.append(String.format("First Packet Time (%d links): %.2f ms (%.2f Tx + %.2f Prop + %.2f Queue)%n",
            numLinks, firstPacketTime, numLinks * packetTransmissionDelay, numLinks * propagationDelayMs, numLinks * queuingDelayMs));
        outputArea.append(String.format("Pipeline Time (Remaining %d packets): %.2f ms%n", numPackets - 1, pipelineTime));
        outputArea.append(String.format("TOTAL PACKET TIME: %.2f ms%n", totalTime));
        return totalTime;
    }

    private void runSimulation() {
        outputArea.setText("");

        if (!getParametersFromUI()) {
            return;
        }

        double circuitTime = simulateCircuitSwitching();
        double packetTime = simulatePacketSwitching();

        String winner;
        double advantage;

        if (circuitTime < packetTime) {
            winner = "Circuit Switching";
            advantage = packetTime - circuitTime;
            resultLabel.setText(String.format(" RESULT: %s is FASTER (%.2f ms advantage).", winner, advantage));
        } else {
            winner = "Packet Switching";
            advantage = circuitTime - packetTime;
            resultLabel.setText(String.format("RESULT: %s is FASTER (%.2f ms advantage).", winner, advantage));
        }

        String table = String.format("\n==============================================\n" +
                                     "|  Comparison   | Total Time (ms) |\n" +
                                     "|---------------|-------------------|\n" +
                                     "| Circuit       | %15.2f |\n" +
                                     "| Packet        | %15.2f |\n" +
                                     "==============================================\n",
                                     circuitTime, packetTime);
        outputArea.append(table);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new InteractiveSwitchingComparisonApp().setVisible(true);
        });
    }
}