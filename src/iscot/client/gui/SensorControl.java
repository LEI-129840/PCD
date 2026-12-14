package iscot.client.gui;


import java.awt.BorderLayout;
import java.util.function.DoubleConsumer;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.util.Hashtable;

public class SensorControl extends JPanel {

    private final JSlider slider;
    private final JLabel valorLabel;
    private final double minimo;
    private final double passo;
    private final String unidade;
    private final DoubleConsumer atualizador;

    public SensorControl(
            String icone,
            String nome,
            String unidade,
            double minimo,
            double maximo,
            double passo,
            double valorInicial,
            DoubleConsumer atualizador) {

        super(new BorderLayout(5, 5));

        if (passo <= 0
                || maximo <= minimo
                || valorInicial < minimo
                || valorInicial > maximo
                || !Double.isFinite(minimo)
                || !Double.isFinite(maximo)
                || !Double.isFinite(passo)
                || !Double.isFinite(valorInicial)) {
            throw new IllegalArgumentException(
                "Intervalo, passo ou valor inicial inválido."
            );
        }

        this.minimo = minimo;
        this.passo = passo;
        this.unidade = unidade;
        this.atualizador = atualizador;

        setBorder(BorderFactory.createTitledBorder(
            icone + " " + nome
        ));

        int numeroPassos = (int) Math.round(
            (maximo - minimo) / passo
        );

        if (numeroPassos < 1) {
            throw new IllegalArgumentException(
                "O intervalo tem de conter pelo menos um passo."
            );
        }

        int passoInicial = (int) Math.round(
            (valorInicial - minimo) / passo
        );

        slider = new JSlider(0, numeroPassos, passoInicial);
        int espacamento = Math.max(1, numeroPassos / 4);
        slider.setMajorTickSpacing(espacamento);
        slider.setPaintTicks(true);

        Hashtable<Integer, JLabel> etiquetas = new Hashtable<>();
        for (int i = 0; i <= numeroPassos; i += espacamento) {
            etiquetas.put(i, new JLabel(formatar(minimo + i * passo)));
        }
        slider.setLabelTable(etiquetas);
        slider.setPaintLabels(true);

        valorLabel = new JLabel("", SwingConstants.CENTER);
        atualizarEtiqueta();

        slider.addChangeListener(e -> {
            atualizarEtiqueta();

            // Comunicar apenas quando o utilizador
            // termina de arrastar o slider.
            if (!slider.getValueIsAdjusting()
                    && this.atualizador != null) {
                this.atualizador.accept(getValor());
            }
        });

        add(slider, BorderLayout.CENTER);
        add(valorLabel, BorderLayout.SOUTH);
    }

    private static String formatar(double valor) {
        if (valor == Math.rint(valor)) {
            return String.valueOf((long) valor);
        }
        return String.format("%.1f", valor);
    }
    
    private void atualizarEtiqueta() {
        valorLabel.setText(
            String.format(
                "%.2f %s",
                getValor(),
                unidade
            )
        );
    }

    public double getValor() {
        return minimo + slider.getValue() * passo;
    }

    public void setValor(double valor) {
        if (!Double.isFinite(valor)
                || valor < minimo
                || valor > minimo + slider.getMaximum() * passo) {
            throw new IllegalArgumentException(
                "Valor fora do intervalo permitido."
            );
        }

        Runnable tarefa = () -> slider.setValue(
            (int) Math.round((valor - minimo) / passo)
        );

        if (SwingUtilities.isEventDispatchThread()) {
            tarefa.run();
        } else {
            SwingUtilities.invokeLater(tarefa);
        }
    }
}
