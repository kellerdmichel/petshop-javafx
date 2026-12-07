package org.example.demo1;

import javafx.beans.binding.Bindings;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.CheckBoxListCell;
import javafx.scene.control.cell.PropertyValueFactory;
import org.example.demo1.model.Atendimento;
import org.example.demo1.model.Cliente;
import org.example.demo1.model.Pet;
import org.example.demo1.model.Servico;
import org.example.demo1.persistencia.PersistenciaException;
import org.example.demo1.repository.AtendimentoRepository;
import org.example.demo1.repository.ClienteRepository;
import org.example.demo1.repository.PetRepository;
import org.example.demo1.repository.ServicoRepository;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class HelloController {

    private static final NumberFormat MOEDA_BR = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    // --- Controles de Tutor / Cliente ---
    @FXML
    private TextField txtNomeCliente;
    @FXML
    private TextField txtTelefoneCliente;
    @FXML
    private TextArea txtObsCliente;
    @FXML
    private TextField txtFiltroCliente;
    @FXML
    private Button btnSalvarCliente;
    @FXML
    private Button btnExcluirCliente;
    @FXML
    private Label lblTotalClientes;
    @FXML
    private TableView<Cliente> tabelaClientes;
    @FXML
    private TableColumn<Cliente, Long> colClienteId;
    @FXML
    private TableColumn<Cliente, String> colClienteNome;
    @FXML
    private TableColumn<Cliente, String> colClienteTelefone;

    // --- Controles de Pet ---
    @FXML
    private TextField txtNomePet;
    @FXML
    private TextField txtEspeciePet;
    @FXML
    private TextField txtRacaPet;
    @FXML
    private TextField txtPesoPet;
    @FXML
    private ComboBox<Cliente> cbTutorPet;
    @FXML
    private TextField txtFiltroPet;
    @FXML
    private Button btnSalvarPet;
    @FXML
    private Button btnExcluirPet;
    @FXML
    private Label lblTotalPets;
    @FXML
    private TableView<Pet> tabelaPets;
    @FXML
    private TableColumn<Pet, Long> colPetId;
    @FXML
    private TableColumn<Pet, String> colPetNome;
    @FXML
    private TableColumn<Pet, String> colPetEspecie;
    @FXML
    private TableColumn<Pet, String> colPetRaca;
    @FXML
    private TableColumn<Pet, Double> colPetPeso;
    @FXML
    private TableColumn<Pet, String> colPetTutor;

    // --- Controles do Fluxo Principal: Atendimento ---
    @FXML
    private ComboBox<Pet> cbPetAtendimento;
    @FXML
    private DatePicker dpDataAtendimento;
    @FXML
    private ComboBox<String> cbStatusAtendimento;
    @FXML
    private TextArea txtObsAtendimento;
    @FXML
    private ListView<Servico> listServicosDisponiveis;
    @FXML
    private Label lblServicosSelecionados;
    @FXML
    private Label lblPreviaTotalAtendimento;
    @FXML
    private Label lblTotalAtendimentos;
    @FXML
    private Label lblFaturamentoFiltrado;
    @FXML
    private ComboBox<String> cbFiltroStatusAtendimento;
    @FXML
    private Button btnRegistrarAtendimento;
    @FXML
    private Button btnExcluirAtendimento;
    @FXML
    private TableView<Atendimento> tabelaAtendimentos;
    @FXML
    private TableColumn<Atendimento, Long> colAtendId;
    @FXML
    private TableColumn<Atendimento, LocalDate> colAtendData;
    @FXML
    private TableColumn<Atendimento, String> colAtendPet;
    @FXML
    private TableColumn<Atendimento, String> colAtendServicos;
    @FXML
    private TableColumn<Atendimento, String> colAtendStatus;
    @FXML
    private TableColumn<Atendimento, BigDecimal> colAtendTotal;

    private final ClienteRepository clienteRepository = new ClienteRepository();
    private final PetRepository petRepository = new PetRepository();
    private final ServicoRepository servicoRepository = new ServicoRepository();
    private final AtendimentoRepository atendimentoRepository = new AtendimentoRepository();

    private final ObservableList<Cliente> clientesObs = FXCollections.observableArrayList();
    private final ObservableList<Pet> petsObs = FXCollections.observableArrayList();
    private final ObservableList<Servico> servicosObs = FXCollections.observableArrayList();
    private final ObservableList<Atendimento> atendimentosObs = FXCollections.observableArrayList();

    // Gatilho observável atualizado sempre que alguma caixinha de serviço muda
    private final BooleanProperty gatilhoSelecaoServicos = new SimpleBooleanProperty(false);
    private final Map<Servico, BooleanProperty> estadoCheckboxes = new LinkedHashMap<>();

    private Cliente clienteSelecionado;
    private Pet petSelecionado;
    private Atendimento atendimentoSelecionado;

    @FXML
    public void initialize() {
        configurarColunas();
        configurarListaServicosComCheckbox();
        configurarBindingsEListeners();
        configurarCombos();

        try {
            servicoRepository.garantirServicosPadrao();
            carregarTodosDados();
        } catch (PersistenciaException ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Erro de Inicialização", ex.getMessage());
        }
    }

    private void configurarColunas() {
        colClienteId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colClienteNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colClienteTelefone.setCellValueFactory(new PropertyValueFactory<>("telefone"));
        tabelaClientes.setItems(clientesObs);

        colPetId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colPetNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colPetEspecie.setCellValueFactory(new PropertyValueFactory<>("especie"));
        colPetRaca.setCellValueFactory(new PropertyValueFactory<>("raca"));
        colPetPeso.setCellValueFactory(new PropertyValueFactory<>("pesoKg"));
        colPetTutor.setCellValueFactory(new PropertyValueFactory<>("nomeTutor"));
        tabelaPets.setItems(petsObs);

        colAtendId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colAtendData.setCellValueFactory(new PropertyValueFactory<>("dataAtendimento"));
        colAtendPet.setCellValueFactory(new PropertyValueFactory<>("nomePet"));
        colAtendServicos.setCellValueFactory(new PropertyValueFactory<>("resumoServicos"));
        colAtendStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colAtendTotal.setCellValueFactory(new PropertyValueFactory<>("valorTotal"));
        tabelaAtendimentos.setItems(atendimentosObs);

        cbTutorPet.setItems(FXCollections.observableArrayList());
        listServicosDisponiveis.setItems(servicosObs);
    }

    private void configurarListaServicosComCheckbox() {
        listServicosDisponiveis.setCellFactory(CheckBoxListCell.forListView(servico -> {
            BooleanProperty prop = estadoCheckboxes.computeIfAbsent(servico, s -> {
                BooleanProperty bp = new SimpleBooleanProperty(false);
                bp.addListener((obs, oldVal, newVal) -> gatilhoSelecaoServicos.set(!gatilhoSelecaoServicos.get()));
                return bp;
            });
            return prop;
        }));
    }

    private void configurarCombos() {
        cbStatusAtendimento.setItems(FXCollections.observableArrayList("Agendado", "Em andamento", "Concluído", "Cancelado"));
        cbStatusAtendimento.getSelectionModel().select("Agendado");
        dpDataAtendimento.setValue(LocalDate.now());

        cbFiltroStatusAtendimento.setItems(FXCollections.observableArrayList("Todos", "Agendado", "Em andamento", "Concluído", "Cancelado"));
        cbFiltroStatusAtendimento.getSelectionModel().select("Todos");
    }

    private void configurarBindingsEListeners() {
        lblTotalClientes.textProperty().bind(Bindings.concat("Tutores: ", Bindings.size(clientesObs)));
        lblTotalPets.textProperty().bind(Bindings.concat("Pets: ", Bindings.size(petsObs)));
        lblTotalAtendimentos.textProperty().bind(Bindings.concat("Atendimentos: ", Bindings.size(atendimentosObs)));

        btnExcluirCliente.disableProperty().bind(tabelaClientes.getSelectionModel().selectedItemProperty().isNull());
        btnExcluirPet.disableProperty().bind(tabelaPets.getSelectionModel().selectedItemProperty().isNull());
        btnExcluirAtendimento.disableProperty().bind(tabelaAtendimentos.getSelectionModel().selectedItemProperty().isNull());

        // Binding calculado do valor total dos serviços marcados
        lblPreviaTotalAtendimento.textProperty().bind(Bindings.createStringBinding(
                () -> {
                    BigDecimal soma = obterServicosMarcados().stream()
                            .map(Servico::getPreco)
                            .filter(Objects::nonNull)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    return "Total previsto: " + MOEDA_BR.format(soma);
                },
                gatilhoSelecaoServicos
        ));

        // Binding exibindo quais ações/serviços estão marcados no momento
        lblServicosSelecionados.textProperty().bind(Bindings.createStringBinding(
                () -> {
                    List<Servico> marcados = obterServicosMarcados();
                    if (marcados.isEmpty()) {
                        return "Ações selecionadas: nenhuma";
                    }
                    String nomes = marcados.stream()
                            .map(Servico::getNome)
                            .collect(Collectors.joining(" + "));
                    return "Ações selecionadas: " + nomes;
                },
                gatilhoSelecaoServicos
        ));

        tabelaClientes.getSelectionModel().selectedItemProperty().addListener((obs, antigo, novo) -> {
            clienteSelecionado = novo;
            if (novo != null) {
                txtNomeCliente.setText(novo.getNome());
                txtTelefoneCliente.setText(novo.getTelefone());
                txtObsCliente.setText(novo.getObservacoes() != null ? novo.getObservacoes() : "");
            }
        });

        tabelaPets.getSelectionModel().selectedItemProperty().addListener((obs, antigo, novo) -> {
            petSelecionado = novo;
            if (novo != null) {
                txtNomePet.setText(novo.getNome());
                txtEspeciePet.setText(novo.getEspecie());
                txtRacaPet.setText(novo.getRaca());
                txtPesoPet.setText(String.valueOf(novo.getPesoKg()));
                cbTutorPet.setValue(novo.getTutor());
            }
        });

        tabelaAtendimentos.getSelectionModel().selectedItemProperty().addListener((obs, antigo, novo) -> {
            atendimentoSelecionado = novo;
            if (novo != null) {
                cbPetAtendimento.setValue(novo.getPet());
                dpDataAtendimento.setValue(novo.getDataAtendimento());
                cbStatusAtendimento.setValue(novo.getStatus());
                txtObsAtendimento.setText(novo.getObservacoes() != null ? novo.getObservacoes() : "");

                Set<Long> idsDoAtendimento = novo.getServicos().stream()
                        .map(Servico::getId)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet());

                for (Servico s : servicosObs) {
                    BooleanProperty bp = estadoCheckboxes.computeIfAbsent(s, k -> {
                        BooleanProperty novoBp = new SimpleBooleanProperty(false);
                        novoBp.addListener((o, oldV, newV) -> gatilhoSelecaoServicos.set(!gatilhoSelecaoServicos.get()));
                        return novoBp;
                    });
                    bp.set(s.getId() != null && idsDoAtendimento.contains(s.getId()));
                }
                gatilhoSelecaoServicos.set(!gatilhoSelecaoServicos.get());
            }
        });

        txtFiltroCliente.textProperty().addListener((obs, oldVal, newVal) -> filtrarClientes());
        txtFiltroPet.textProperty().addListener((obs, oldVal, newVal) -> filtrarPets());
        cbFiltroStatusAtendimento.valueProperty().addListener((obs, oldVal, newVal) -> filtrarAtendimentos());

        atendimentosObs.addListener((ListChangeListener<Atendimento>) c -> atualizarFaturamentoFiltrado());
    }

    private List<Servico> obterServicosMarcados() {
        return servicosObs.stream()
                .filter(s -> {
                    BooleanProperty bp = estadoCheckboxes.get(s);
                    return bp != null && bp.get();
                })
                .collect(Collectors.toList());
    }

    private void limparCheckboxesServicos() {
        estadoCheckboxes.values().forEach(bp -> bp.set(false));
        gatilhoSelecaoServicos.set(!gatilhoSelecaoServicos.get());
    }

    private void carregarTodosDados() {
        List<Cliente> clientes = clienteRepository.listarTodos();
        clientesObs.setAll(clientes);
        cbTutorPet.setItems(FXCollections.observableArrayList(clientes));

        List<Pet> pets = petRepository.listarTodos();
        petsObs.setAll(pets);
        cbPetAtendimento.setItems(FXCollections.observableArrayList(pets));

        List<Servico> servicos = servicoRepository.listarTodos();
        for (Servico s : servicos) {
            estadoCheckboxes.computeIfAbsent(s, k -> {
                BooleanProperty bp = new SimpleBooleanProperty(false);
                bp.addListener((obs, oldVal, newVal) -> gatilhoSelecaoServicos.set(!gatilhoSelecaoServicos.get()));
                return bp;
            });
        }
        servicosObs.setAll(servicos);

        List<Atendimento> atendimentos = atendimentoRepository.listarTodos();
        atendimentosObs.setAll(atendimentos);
        atualizarFaturamentoFiltrado();
    }

    // --- Ações de Cliente ---
    @FXML
    protected void onSalvarCliente() {
        String nome = txtNomeCliente.getText() != null ? txtNomeCliente.getText().trim() : "";
        String telefone = txtTelefoneCliente.getText() != null ? txtTelefoneCliente.getText().trim() : "";
        String obs = txtObsCliente.getText() != null ? txtObsCliente.getText().trim() : "";

        if (nome.isEmpty() || telefone.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Dados Incompletos", "Informe o nome e o telefone do tutor.");
            return;
        }

        if (!telefoneCelularValido(telefone)) {
            mostrarAlerta(Alert.AlertType.WARNING, "Número Inválido", "O número de celular é inválido. Digite apenas números com DDD (10 ou 11 dígitos).");
            return;
        }

        try {
            Cliente alvo = (clienteSelecionado != null) ? clienteSelecionado : new Cliente();
            alvo.setNome(nome);
            alvo.setTelefone(telefone);
            alvo.setObservacoes(obs);

            clienteRepository.salvar(alvo);
            limparFormularioCliente();
            carregarTodosDados();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Sucesso", "Tutor salvo com sucesso!");
        } catch (PersistenciaException ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Erro ao Salvar", ex.getMessage());
        }
    }

    private boolean telefoneCelularValido(String telefone) {
        // Rejeita se contiver letras ou símbolos diferentes de espaços, parênteses, traço e ponto
        if (!telefone.matches("[0-9()\\s.-]+")) {
            return false;
        }
        String apenasDigitos = telefone.replaceAll("\\D", "");
        return apenasDigitos.length() == 10 || apenasDigitos.length() == 11;
    }

    @FXML
    protected void onExcluirCliente() {
        if (clienteSelecionado == null) {
            return;
        }
        if (!confirmarExclusao("Deseja realmente excluir o tutor \"" + clienteSelecionado.getNome() + "\" e seus pets?")) {
            return;
        }
        try {
            clienteRepository.excluir(clienteSelecionado);
            limparFormularioCliente();
            carregarTodosDados();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Excluído", "Tutor removido com sucesso.");
        } catch (PersistenciaException ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Erro na Exclusão", ex.getMessage());
        }
    }

    @FXML
    protected void onLimparCliente() {
        limparFormularioCliente();
    }

    private void limparFormularioCliente() {
        clienteSelecionado = null;
        tabelaClientes.getSelectionModel().clearSelection();
        txtNomeCliente.clear();
        txtTelefoneCliente.clear();
        txtObsCliente.clear();
    }

    // --- Ações de Pet ---
    @FXML
    protected void onSalvarPet() {
        String nome = txtNomePet.getText() != null ? txtNomePet.getText().trim() : "";
        String especie = txtEspeciePet.getText() != null ? txtEspeciePet.getText().trim() : "";
        String raca = txtRacaPet.getText() != null ? txtRacaPet.getText().trim() : "";
        String pesoTexto = txtPesoPet.getText() != null ? txtPesoPet.getText().trim().replace(",", ".") : "";
        Cliente tutor = cbTutorPet.getValue();

        if (nome.isEmpty() || especie.isEmpty() || raca.isEmpty() || pesoTexto.isEmpty() || tutor == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validação", "Preencha nome, espécie, raça, peso e selecione o tutor.");
            return;
        }

        double peso;
        try {
            peso = Double.parseDouble(pesoTexto);
            if (peso <= 0) {
                mostrarAlerta(Alert.AlertType.WARNING, "Peso Inválido", "O peso do pet deve ser maior que zero.");
                return;
            }
        } catch (NumberFormatException ex) {
            mostrarAlerta(Alert.AlertType.WARNING, "Formato Inválido", "Digite um número válido para o peso (ex.: 8.5).");
            return;
        }

        try {
            Pet alvo = (petSelecionado != null) ? petSelecionado : new Pet();
            alvo.setNome(nome);
            alvo.setEspecie(especie);
            alvo.setRaca(raca);
            alvo.setPesoKg(peso);
            alvo.setTutor(tutor);

            petRepository.salvar(alvo);
            limparFormularioPet();
            carregarTodosDados();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Sucesso", "Pet salvo com sucesso!");
        } catch (PersistenciaException ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Erro ao Salvar Pet", ex.getMessage());
        }
    }

    @FXML
    protected void onExcluirPet() {
        if (petSelecionado == null) {
            return;
        }
        if (!confirmarExclusao("Deseja excluir o pet \"" + petSelecionado.getNome() + "\"?")) {
            return;
        }
        try {
            petRepository.excluir(petSelecionado);
            limparFormularioPet();
            carregarTodosDados();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Excluído", "Pet excluído com sucesso.");
        } catch (PersistenciaException ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Erro na Exclusão", ex.getMessage());
        }
    }

    @FXML
    protected void onLimparPet() {
        limparFormularioPet();
    }

    private void limparFormularioPet() {
        petSelecionado = null;
        tabelaPets.getSelectionModel().clearSelection();
        txtNomePet.clear();
        txtEspeciePet.clear();
        txtRacaPet.clear();
        txtPesoPet.clear();
        cbTutorPet.getSelectionModel().clearSelection();
    }

    // --- Fluxo Principal: Atendimento ---
    @FXML
    protected void onRegistrarAtendimento() {
        Pet pet = cbPetAtendimento.getValue();
        LocalDate data = dpDataAtendimento.getValue();
        String status = cbStatusAtendimento.getValue();
        String obs = txtObsAtendimento.getText() != null ? txtObsAtendimento.getText().trim() : "";
        List<Servico> selecionados = obterServicosMarcados();

        if (pet == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atenção", "Selecione um pet para o atendimento.");
            return;
        }
        if (data == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atenção", "Informe a data do atendimento.");
            return;
        }
        if (selecionados.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atenção", "Marque pelo menos um serviço/ação na lista.");
            return;
        }

        try {
            Atendimento alvo = (atendimentoSelecionado != null) ? atendimentoSelecionado : new Atendimento();
            alvo.setPet(pet);
            alvo.setDataAtendimento(data);
            alvo.setStatus(status != null ? status : "Agendado");
            alvo.setObservacoes(obs);
            alvo.setServicos(selecionados);

            atendimentoRepository.salvarComRelacionamentos(alvo);
            limparFormularioAtendimento();
            carregarTodosDados();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Atendimento Registrado", "Atendimento com os serviços selecionados foi salvo com sucesso!");
        } catch (PersistenciaException ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Erro na Transação", ex.getMessage());
        }
    }

    @FXML
    protected void onExcluirAtendimento() {
        if (atendimentoSelecionado == null) {
            return;
        }
        if (!confirmarExclusao("Deseja excluir o atendimento #" + atendimentoSelecionado.getId() + "?")) {
            return;
        }
        try {
            atendimentoRepository.excluir(atendimentoSelecionado);
            limparFormularioAtendimento();
            carregarTodosDados();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Excluído", "Atendimento excluído com sucesso.");
        } catch (PersistenciaException ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Erro ao Excluir", ex.getMessage());
        }
    }

    @FXML
    protected void onLimparAtendimento() {
        limparFormularioAtendimento();
    }

    private void limparFormularioAtendimento() {
        atendimentoSelecionado = null;
        tabelaAtendimentos.getSelectionModel().clearSelection();
        cbPetAtendimento.getSelectionModel().clearSelection();
        dpDataAtendimento.setValue(LocalDate.now());
        cbStatusAtendimento.getSelectionModel().select("Agendado");
        txtObsAtendimento.clear();
        limparCheckboxesServicos();
    }

    // --- Lambdas e Streams para Pesquisa, Filtro e Totais ---
    private void filtrarClientes() {
        String termo = txtFiltroCliente.getText() != null ? txtFiltroCliente.getText().trim().toLowerCase() : "";
        List<Cliente> todos = clienteRepository.listarTodos();
        List<Cliente> filtrados = todos.stream()
                .filter(c -> termo.isEmpty()
                        || c.getNome().toLowerCase().contains(termo)
                        || c.getTelefone().toLowerCase().contains(termo))
                .sorted(Comparator.comparing(Cliente::getNome, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
        clientesObs.setAll(filtrados);
    }

    private void filtrarPets() {
        String termo = txtFiltroPet.getText() != null ? txtFiltroPet.getText().trim().toLowerCase() : "";
        List<Pet> todos = petRepository.listarTodos();
        List<Pet> filtrados = todos.stream()
                .filter(p -> termo.isEmpty()
                        || p.getNome().toLowerCase().contains(termo)
                        || p.getEspecie().toLowerCase().contains(termo)
                        || p.getNomeTutor().toLowerCase().contains(termo))
                .sorted(Comparator.comparing(Pet::getNome, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
        petsObs.setAll(filtrados);
    }

    private void filtrarAtendimentos() {
        String statusFiltro = cbFiltroStatusAtendimento.getValue();
        List<Atendimento> todos = atendimentoRepository.listarTodos();
        List<Atendimento> filtrados = todos.stream()
                .filter(a -> statusFiltro == null || "Todos".equals(statusFiltro) || statusFiltro.equals(a.getStatus()))
                .collect(Collectors.toList());
        atendimentosObs.setAll(filtrados);
        atualizarFaturamentoFiltrado();
    }

    private void atualizarFaturamentoFiltrado() {
        BigDecimal total = atendimentosObs.stream()
                .filter(a -> !"Cancelado".equalsIgnoreCase(a.getStatus()))
                .map(Atendimento::getValorTotal)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        lblFaturamentoFiltrado.setText("Receita (não cancelados): " + MOEDA_BR.format(total));
    }

    private boolean confirmarExclusao(String mensagem) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmação");
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        Optional<ButtonType> resultado = alert.showAndWait();
        return resultado.isPresent() && resultado.get() == ButtonType.OK;
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensagem) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }
}