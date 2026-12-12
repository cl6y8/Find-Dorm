import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.*;
import java.awt.*;
import javax.swing.text.MaskFormatter;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.FileWriter;
import java.io.FileReader;
import java.io.BufferedReader;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import javax.swing.table.DefaultTableModel;
import java.text.ParseException;
import java.time.LocalDate;
import java.util.Random;

class LostItem {
    String name;
    String place;
    String date;
    String description;
    String status;
    String imagePath;
}

class Item extends LostItem {
    Item(String name, String place, String date, String description, String status, String imagePath) {
        this.name = name;
        this.place = place;
        this.date = date;
        this.description = description;
        this.status = status;
        this.imagePath = imagePath;
    }
}

public class Main {
    private static java.util.List<Integer> filewitch = new java.util.ArrayList<>();

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(
                    new FlatLightLaf());
        } catch (Exception e) {
            e.printStackTrace();
        }
        JFrame frame = new JFrame("Find-Dorm");

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(245, 248, 252));
        panel.setBorder(BorderFactory.createEmptyBorder(50, 20, 30, 20));


        JLabel mainTitle = new JLabel("Find-Dorm");
        mainTitle.setFont(new Font("맑은 고딕", Font.BOLD, 32));
        mainTitle.setForeground(new Color(40, 60, 90));
        mainTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(mainTitle);
        panel.add(Box.createVerticalStrut(10));

        JLabel title2 = new JLabel("기숙사 분실물 검색 및 관리 프로그램");
        title2.setFont(new Font("맑은 고딕", Font.PLAIN, 14));
        title2.setForeground(new Color(100, 115, 135));
        title2.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(title2);
        panel.add(Box.createVerticalStrut(40));

        CardLayout cardLayout = new CardLayout();
        JPanel mainPanel = new JPanel(cardLayout);
        String[] columnNames = {
                "번호", "물건 이름", "발견 장소", "발견 날짜", "상태", "상세보기"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0);

        JButton button = new JButton("✎  분실물 등록");
        button.setPreferredSize(new Dimension(200, 40));
        button.setMaximumSize(new Dimension(200, 40));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.addActionListener(e -> {
            cardLayout.show(mainPanel, "register");
        });
        panel.add(button);
        panel.add(Box.createVerticalStrut(8));

        JButton search = new JButton("⌕  분실물 검색");
        search.setPreferredSize(new Dimension(200, 40));
        search.setMaximumSize(new Dimension(200, 40));
        search.setAlignmentX(Component.CENTER_ALIGNMENT);
        search.addActionListener(e ->
                cardLayout.show(mainPanel, "search"));
        panel.add(search);
        panel.add(Box.createVerticalStrut(8));

        JButton list = new JButton("☷  분실물 목록");
        list.setPreferredSize(new Dimension(200, 40));
        list.setMaximumSize(new Dimension(200, 40));
        list.setAlignmentX(Component.CENTER_ALIGNMENT);
        list.addActionListener(e -> {
            cardLayout.show(mainPanel, "list");
            loadLostItems(tableModel);
        });
        panel.add(list);

        //분실물 등록화면
        JPanel register = new JPanel(new BorderLayout(15, 15));
        register.setBackground(new Color(245, 248, 252));
        register.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);

        JButton backButton = new JButton("←");
        backButton.setPreferredSize(new Dimension(38, 32));
        backButton.addActionListener(e ->
                cardLayout.show(mainPanel, "menu"));

        JLabel title = new JLabel("분실물 등록", JLabel.CENTER);
        title.setFont(new Font("맑은 고딕", Font.BOLD, 20));
        title.setForeground(new Color(35, 48, 65));
        topPanel.add(backButton, BorderLayout.WEST);
        topPanel.add(title, BorderLayout.CENTER);
        register.add(topPanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15));
        GridBagConstraints cortis = new GridBagConstraints();
        cortis.insets = new Insets(6, 8, 6, 8);
        cortis.anchor = GridBagConstraints.WEST;

        // 물건이름(자체)
        JLabel nameLabel = new JLabel("물건 이름");
        cortis.gridx = 0;
        cortis.gridy = 0;
        formPanel.add(nameLabel, cortis);

        // 물건이름 입력창
        JTextField nameField = new JTextField(15);
        nameField.setPreferredSize(new Dimension(200, 34));
        nameField.setFont(new Font("맑은 고딕", Font.PLAIN, 13));
        cortis.gridx = 1;
        cortis.gridy = 0;
        cortis.fill = GridBagConstraints.HORIZONTAL;
        cortis.weightx = 1.0;
        formPanel.add(nameField, cortis);

        // 발견장소(자체)
        JLabel placeLabel = new JLabel("발견 장소");
        cortis.gridx = 0;
        cortis.gridy = 1;
        formPanel.add(placeLabel, cortis);

        // 발견장소 입력창
        JTextField placeField = new JTextField(15);
        placeField.setPreferredSize(new Dimension(200, 34));
        placeField.setFont(new Font("맑은 고딕", Font.PLAIN, 13));
        cortis.gridx = 1;
        cortis.gridy = 1;
        formPanel.add(placeField, cortis);

        // 발견날짜(자체)
        JLabel dateLabel = new JLabel("발견 날짜");
        cortis.gridx = 0;
        cortis.gridy = 2;
        formPanel.add(dateLabel, cortis);

        // 발견날짜 입력창
        JFormattedTextField dateField;
        try {
            MaskFormatter dateMask = new MaskFormatter("####-##-##");
            dateMask.setPlaceholderCharacter(' ');
            dateField = new JFormattedTextField(dateMask);
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
        dateField.setPreferredSize(new Dimension(200, 34));
        dateField.setFont(new Font("맑은 고딕", Font.PLAIN, 13));
        cortis.gridx = 1;
        cortis.gridy = 2;
        cortis.fill = GridBagConstraints.HORIZONTAL;
        cortis.weightx = 1.0;
        formPanel.add(dateField, cortis);

        // 상세설명(자체)
        JLabel descriptionLabel = new JLabel("상세 설명");
        cortis.gridx = 0;
        cortis.gridy = 3;
        cortis.anchor = GridBagConstraints.NORTHWEST;
        formPanel.add(descriptionLabel, cortis);

        // 상세 설명 입력창
        JTextArea descriptionField = new JTextArea(4, 15);
        descriptionField.setFont(new Font("맑은 고딕", Font.PLAIN, 13));
        descriptionField.setLineWrap(true); //줄바꿈
        descriptionField.setWrapStyleWord(true); //텍스트가 영역을 벗어나면 줄바꿈
        JScrollPane descriptionScroll = new JScrollPane(descriptionField);
        cortis.gridx = 1;
        cortis.gridy = 3;
        cortis.fill = GridBagConstraints.BOTH;
        cortis.weightx = 1.0;
        cortis.weighty = 1.0;
        formPanel.add(descriptionScroll, cortis);

        // 입력안한거 있으면 입력하라고 표시해줌
        JLabel errorLabel = new JLabel(" ");
        errorLabel.setForeground(Color.RED);
        errorLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 12));

        // 분실물 등록 버튼
        JButton submitButton = new JButton("등록하기");
        submitButton.setPreferredSize(new Dimension(150, 38));
        submitButton.setFont(new Font("맑은 고딕", Font.BOLD, 13));
        submitButton.setBackground(new Color(45, 125, 245));
        submitButton.setForeground(Color.WHITE);
        submitButton.setFocusPainted(false);
        submitButton.setBorderPainted(false);
        submitButton.setOpaque(true);


        JLabel imageLabel = new JLabel("분실물 사진");
        JButton imageButton = new JButton("+ 사진 추가");
        JLabel noimageLabel = new JLabel("사진을 선택해 주세요.");

        JLabel miriLabel = new JLabel();
        miriLabel.setHorizontalAlignment(JLabel.CENTER);
        miriLabel.setPreferredSize(new Dimension(120, 100));
        miriLabel.setBorder(
                BorderFactory.createLineBorder(new Color(210, 220, 230))
        );

        final File[] selectedImage = {null};
        imageButton.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("분실물 사진 선택");
            int result = chooser.showOpenDialog(register);

            //파일 가져오기
            if (result == JFileChooser.APPROVE_OPTION) {
                File file = chooser.getSelectedFile();
                ImageIcon originalIcon = new ImageIcon(file.getAbsolutePath());

                if (originalIcon.getIconWidth() > 0) {
                    selectedImage[0] = file;
                    noimageLabel.setText(file.getName());
                    Image scaledImage = originalIcon.getImage()
                            .getScaledInstance(120, 100, Image.SCALE_SMOOTH);
                    miriLabel.setIcon(new ImageIcon(scaledImage));
                    miriLabel.setText("");
                } else {
                    noimageLabel.setText("이미지를 열 수 없습니다.");
                }
            }
        });

        //사진첨부버튼옆에 파일의 이름이 표시됨
        JPanel imageInfoPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 0)
        );
        imageInfoPanel.setOpaque(false);
        imageInfoPanel.add(imageButton);
        imageInfoPanel.add(noimageLabel);

        //사진 미리보기 및 사진첨부버튼
        JPanel imageContentPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 0, 5)
        );
        imageContentPanel.setOpaque(false);
        imageContentPanel.add(miriLabel);
        imageContentPanel.add(imageInfoPanel);

        //사진설명라벨 위치
        cortis.gridx = 0;
        cortis.gridy = 4;
        cortis.gridwidth = 1;
        cortis.weightx = 0;
        cortis.weighty = 0;
        cortis.fill = GridBagConstraints.NONE;
        cortis.anchor = GridBagConstraints.NORTHWEST;
        formPanel.add(imageLabel, cortis);

        //사진 미리보기 영역 위치
        cortis.gridx = 1;
        cortis.gridy = 4;
        cortis.weightx = 1.0;
        cortis.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(imageContentPanel, cortis);

        //등록버튼위치
        cortis.gridx = 0;
        cortis.gridy = 5;
        cortis.gridwidth = 2;
        cortis.weightx = 1.0;
        cortis.weighty = 0;
        cortis.fill = GridBagConstraints.NONE;
        cortis.anchor = GridBagConstraints.CENTER;
        cortis.insets = new Insets(20, 8, 6, 8);
        formPanel.add(submitButton, cortis);

        //오류 메시지 위치
        cortis.gridy = 6;
        cortis.insets = new Insets(4, 8, 4, 8);
        formPanel.add(errorLabel, cortis);

        // 등록 버튼 기능(입력내용가져오기)
        submitButton.addActionListener(e -> {
            String name = nameField.getText().trim();
            String place = placeField.getText().trim();
            String date = dateField.getText().trim();
            String description = descriptionField.getText().trim();

            // 중복 물건 확인
            int joongbok = countDuplicateItems(name);
            if (joongbok > 0) {
                int choice = JOptionPane.showConfirmDialog(
                        register,
                        "이미 보관 중인 '" + name + "'이(가) "
                                + joongbok + "건 있습니다.\n"
                                + "목록을 먼저 확인하시겠습니까?",
                        "중복 물건 확인",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE);

                if (choice == JOptionPane.YES_OPTION) {
                    loadLostItems(tableModel);
                    cardLayout.show(mainPanel, "list");
                    return;
                }
            }
            if (name.contains("|")
                    || place.contains("|")
                    || date.contains("|")
                    || description.contains("|")) {
                errorLabel.setText("| 기호는 입력할 수 없습니다.");
                return;
            }
            errorLabel.setText(" ");

            String savedImagePath = "";
            if (selectedImage[0] != null) {
                try {
                    File imgDir = new File("images");
                    if (!imgDir.exists() && !imgDir.mkdirs()) {
                        errorLabel.setText("사진 저장 폴더를 만들 수 없습니다.");
                        return;
                    }
                    String fileName = System.currentTimeMillis() + "_" + selectedImage[0].getName(); //사진파일의 저장이름을 만듦
                    // 사진이 복사될 목적지 파일의 경로를 지정및저장
                    File destFile = new File(imgDir, fileName);
                    Files.copy(selectedImage[0].toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    savedImagePath = destFile.getPath();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
            //분실물 객체 생성
            Item item = new Item(name, place, date, description, "보관 중", savedImagePath);

            String newItemLine = item.name + "|" + item.place + "|" +
                    item.date + "|" + item.description + "|" +
                    item.status + "||" + item.imagePath;

            try (FileWriter writer = new FileWriter("lost_items.txt", true)) {
                writer.write(newItemLine + System.lineSeparator());
            } catch (Exception ex) {
                ex.printStackTrace();
                return;
            }

            //등록이 완료됀 후 입력창을 싹지우고 목록화면으로 이동
            nameField.setText("");
            placeField.setText("");
            dateField.setValue(null);
            descriptionField.setText("");
            selectedImage[0] = null;
            noimageLabel.setText("사진을 선택해 주세요.");
            miriLabel.setIcon(null);
            miriLabel.setText("");
            loadLostItems(tableModel);
            cardLayout.show(mainPanel, "list");
        });

        register.add(formPanel, BorderLayout.CENTER);


        //분실물 상세보기 화면
        JPanel detailPanel = new JPanel(new BorderLayout(15, 15));
        detailPanel.setBackground(new Color(245, 248, 252));
        detailPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JPanel detailTopPanel = new JPanel(new BorderLayout());
        detailTopPanel.setOpaque(false);

        JButton detailBackButton = new JButton("←");
        detailBackButton.setPreferredSize(new Dimension(38, 32));
        detailBackButton.addActionListener(e ->
                cardLayout.show(mainPanel, "list")
        );

        JLabel detailTitle = new JLabel("분실물 상세보기", JLabel.CENTER);
        detailTitle.setFont(new Font("맑은 고딕", Font.BOLD, 20));
        detailTitle.setForeground(new Color(35, 48, 65));
        detailTopPanel.add(detailBackButton, BorderLayout.WEST);
        detailTopPanel.add(detailTitle, BorderLayout.CENTER);
        detailPanel.add(detailTopPanel, BorderLayout.NORTH);

        JPanel detailContentPanel = new JPanel(new BorderLayout(20, 10));
        detailContentPanel.setBackground(Color.WHITE);
        detailContentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 왼쪽 사진 영역(사진을 첨부안했을때)
        JLabel detailImage = new JLabel("사진 없음", JLabel.CENTER);
        detailImage.setPreferredSize(new Dimension(280, 520));
        detailImage.setBorder(BorderFactory.createLineBorder(new Color(220, 225, 235)));
        detailImage.setOpaque(true);
        detailImage.setBackground(Color.WHITE);
        detailContentPanel.add(detailImage, BorderLayout.WEST);

        // 오른쪽 정보 영역
        JPanel detailInfoPanel = new JPanel(new GridLayout(6, 2, 8, 10));
        detailInfoPanel.setBackground(Color.WHITE);

        JLabel detailName = new JLabel();
        JLabel detailPlace = new JLabel();
        JLabel detailDate = new JLabel();
        JTextArea detailDescription = new JTextArea();
        detailDescription.setEditable(false);
        detailDescription.setLineWrap(true); //칸넘어가면 줄바꿈
        detailDescription.setWrapStyleWord(true); //단어단위 줄바꿈
        detailDescription.setBackground(Color.WHITE);
        JScrollPane descScroll = new JScrollPane(detailDescription);
        descScroll.setBorder(null);

        JLabel detailStatus = new JLabel();

        detailInfoPanel.add(new JLabel("물건 이름"));
        detailInfoPanel.add(detailName);
        detailInfoPanel.add(new JLabel("발견 장소"));
        detailInfoPanel.add(detailPlace);
        detailInfoPanel.add(new JLabel("발견 날짜"));
        detailInfoPanel.add(detailDate);
        detailInfoPanel.add(new JLabel("상세 설명"));
        detailInfoPanel.add(descScroll);
        detailInfoPanel.add(new JLabel("상태"));
        detailInfoPanel.add(detailStatus);

        detailContentPanel.add(detailInfoPanel, BorderLayout.CENTER);
        detailPanel.add(detailContentPanel, BorderLayout.CENTER);


        // 분실물 목록 화면
        JPanel listPanel = new JPanel(new BorderLayout(15, 15));
        listPanel.setBackground(new Color(245, 248, 252));
        listPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JPanel listTopPanel = new JPanel(new BorderLayout());
        listTopPanel.setOpaque(false);

        JButton listBackButton = new JButton("←");
        listBackButton.setPreferredSize(new Dimension(38, 32));
        listBackButton.addActionListener(e ->
                cardLayout.show(mainPanel, "menu"));

        JLabel listTitle = new JLabel("분실물 목록", JLabel.CENTER);
        listTitle.setFont(new Font("맑은 고딕", Font.BOLD, 20));
        listTitle.setForeground(new Color(35, 48, 65));
        listTopPanel.add(listBackButton, BorderLayout.WEST);
        listTopPanel.add(listTitle, BorderLayout.CENTER);
        listPanel.add(listTopPanel, BorderLayout.NORTH);

        JTable table = new JTable(tableModel);
        table.setRowHeight(30);
        table.setSurrendersFocusOnKeystroke(true);

        // 상태 버튼의 모양
        table.getColumnModel().getColumn(4).setCellRenderer(
                (t, value, selected, focus, row, column) -> {
                    JButton statusButton = new JButton(
                            value == null ? "보관 중" : value.toString()
                    );
                    statusButton.setFocusPainted(false);
                    return statusButton;
                }
        );

        // 상태 버튼 (보관중<->수령완료)
        table.getColumnModel().getColumn(4).setCellEditor(
                new DefaultCellEditor(new JTextField()) {
                    private final JButton howButton = new JButton();
                    private String hownowValue;

                    {
                        setClickCountToStart(1);
                        howButton.setFocusPainted(false);
                        howButton.addActionListener(e -> {
                            int row = table.getEditingRow();
                            if (row != -1) {
                                int modelRow = table.convertRowIndexToModel(row);

                                String oldStatus = hownowValue;
                                String newStatus = oldStatus.equals("보관 중")
                                        ? "수령 완료" : "보관 중";

                                if (updateItemStatusByIndex(modelRow, newStatus)) {
                                    fireEditingStopped();
                                    loadLostItems(tableModel);
                                } else {
                                    fireEditingCanceled();
                                }
                            }
                        });
                    }

                    @Override
                    public Component getTableCellEditorComponent(
                            JTable t, Object value, boolean selected,
                            int row, int column) {
                        hownowValue = value == null ? "보관 중" : value.toString();
                        howButton.setText(hownowValue);
                        return howButton;
                    }

                    @Override
                    public Object getCellEditorValue() {
                        return hownowValue;
                    }
                }
        );

        //상세보기-보기버튼 기능 연결
        table.getColumnModel().getColumn(5).setCellRenderer(
                (t, value, selected, focus, row, column) -> {
                    JButton viewButton = new JButton("보기");
                    viewButton.setFocusPainted(false);
                    return viewButton;
                }
        );

        //상세보기 버튼 설정
        table.getColumnModel().getColumn(5).setCellEditor(
                new DefaultCellEditor(new JTextField()) {
                    private final JButton seeingButton = new JButton("보기");

                    { //
                        setClickCountToStart(1);
                        seeingButton.setFocusPainted(false);
                        seeingButton.addActionListener(e -> {
                            int row = table.getEditingRow();
                            if (row != -1) {
                                int modelRow = table.convertRowIndexToModel(row);
                                if (modelRow >= 0 && modelRow < filewitch.size()) {
                                    int fileIndex = filewitch.get(modelRow);

                                    // 파일에서 해당 항목의 상세 정보를 읽어와 상세보기 화면에 보여줌
                                    File file = new File("lost_items.txt");
                                    if (file.exists()) {
                                        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                                            String line;
                                            int currentIndex = 0;
                                            while ((line = reader.readLine()) != null) {
                                                if (line.trim().isEmpty()) continue;
                                                if (currentIndex == fileIndex) {
                                                    String[] data = line.split("\\|", -1);
                                                    detailName.setText(data.length > 0 ? data[0] : "");
                                                    detailPlace.setText(data.length > 1 ? data[1] : "");
                                                    detailDate.setText(data.length > 2 ? data[2] : "");
                                                    detailDescription.setText(data.length > 3 ? data[3] : "");
                                                    detailStatus.setText(data.length > 4 && !data[4].isEmpty() ? data[4] : "보관 중");

                                                    String imagePath = data.length > 6 ? data[6] : "";
                                                    if (!imagePath.isEmpty()) {
                                                        File imgFile = new File(imagePath);
                                                        if (imgFile.exists()) {
                                                            ImageIcon icon = new ImageIcon(imagePath);
                                                            int imageWidth = icon.getIconWidth();
                                                            int imageHeight = icon.getIconHeight();

                                                            double ratio = Math.min(280.0 / imageWidth, 520.0 / imageHeight);

                                                            int newWidth = (int) (imageWidth * ratio);
                                                            int newHeight = (int) (imageHeight * ratio);

                                                            Image scaled = icon.getImage().getScaledInstance(
                                                                    newWidth, newHeight, Image.SCALE_SMOOTH
                                                            );

                                                            detailImage.setIcon(new ImageIcon(scaled));
                                                            detailImage.setText("");
                                                        } else {
                                                            detailImage.setIcon(null);
                                                            detailImage.setText("이미지 없음");
                                                        }
                                                    } else {
                                                        detailImage.setIcon(null);
                                                        detailImage.setText("사진 없음");
                                                    }
                                                    break;
                                                }
                                                currentIndex++;
                                            }
                                        } catch (Exception ex) {
                                            ex.printStackTrace();
                                        }
                                    }
                                    cardLayout.show(mainPanel, "detail");
                                }
                                fireEditingStopped();
                            }
                        });
                    }

                    @Override
                    public Component getTableCellEditorComponent(
                            JTable t, Object value, boolean selected,
                            int row, int column) {
                        return seeingButton;
                    }

                    @Override
                    public Object getCellEditorValue() {
                        return "보기";
                    }
                }
        );

        JScrollPane scrollPane = new JScrollPane(table);
        listPanel.add(scrollPane, BorderLayout.CENTER);

        // 분실물 검색 화면
        JPanel searchPanel = new JPanel(new BorderLayout(15, 15));
        searchPanel.setBackground(new Color(245, 248, 252));
        searchPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        // 상단 영역
        JPanel searchTopPanel = new JPanel(new BorderLayout());
        searchTopPanel.setOpaque(false);

        JButton searchBackButton = new JButton("←");
        searchBackButton.setPreferredSize(new Dimension(40, 35));
        searchBackButton.addActionListener(e ->
                cardLayout.show(mainPanel, "menu"));

        JLabel searchTitle = new JLabel("           분실물 검색");
        searchTitle.setFont(new Font("맑은 고딕", Font.BOLD, 20));

        searchTopPanel.add(searchBackButton, BorderLayout.WEST);
        searchTopPanel.add(searchTitle, BorderLayout.CENTER);
        searchPanel.add(searchTopPanel, BorderLayout.NORTH);

        // 검색 입력 영역
        JPanel searchContentPanel = new JPanel(new BorderLayout(10, 15));
        searchContentPanel.setBackground(Color.WHITE);
        searchContentPanel.setBorder(
                BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel searchInputPanel = new JPanel(new BorderLayout(10, 0));
        searchInputPanel.setOpaque(false);

        JTextField searchField = new JTextField();
        searchField.setFont(new Font("맑은 고딕", Font.PLAIN, 14));
        searchField.setPreferredSize(new Dimension(200, 38));

        JButton searchingButton = new JButton("검색");

        searchInputPanel.add(searchField, BorderLayout.CENTER);
        searchInputPanel.add(searchingButton, BorderLayout.EAST);

        searchContentPanel.add(searchInputPanel, BorderLayout.NORTH);

        // 검색 결과 테이블
        String[] searchColumns = {
                "번호", "물건 이름", "발견 장소", "발견 날짜",
                "상태", "상세 설명", "사진 경로"
        };

        //표내용 수정불가
        DefaultTableModel searchModel =
                new DefaultTableModel(searchColumns, 0) {
                    @Override
                    public boolean isCellEditable(int row, int column) {
                        return false;
                    }
                };

        JTable searchTable = new JTable(searchModel);
        searchTable.setRowHeight(32);

        // 검색시 나온것들을 간단하게(상세설명,상태x)
        searchTable.removeColumn(
                searchTable.getColumnModel().getColumn(6)
        );
        searchTable.removeColumn(
                searchTable.getColumnModel().getColumn(5)
        );
        searchTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = searchTable.getSelectedRow();

                if (row == -1) {
                    return;
                }

                int modelRow = searchTable.convertRowIndexToModel(row);

                // 검색 결과의 정보를 상세보기 화면에 전달
                detailName.setText(
                        searchModel.getValueAt(modelRow, 1).toString());

                detailPlace.setText(
                        searchModel.getValueAt(modelRow, 2).toString());

                detailDate.setText(
                        searchModel.getValueAt(modelRow, 3).toString());

                detailStatus.setText(
                        searchModel.getValueAt(modelRow, 4).toString());

                detailDescription.setText(
                        searchModel.getValueAt(modelRow, 5).toString());

                // 사진 표시
                String imagePath =
                        searchModel.getValueAt(modelRow, 6).toString();

                detailImage.setIcon(null);

                if (!imagePath.isEmpty()) {
                    File imgFile = new File(imagePath);

                    if (imgFile.exists()) {
                        ImageIcon icon = new ImageIcon(imagePath);

                        int imageWidth = icon.getIconWidth();
                        int imageHeight = icon.getIconHeight();

                        if (imageWidth > 0 && imageHeight > 0) {
                            double ratio = Math.min(
                                    280.0 / imageWidth,
                                    520.0 / imageHeight
                            );

                            int newWidth = (int) (imageWidth * ratio);
                            int newHeight = (int) (imageHeight * ratio);

                            Image scaled = icon.getImage().getScaledInstance(
                                    newWidth, newHeight, Image.SCALE_SMOOTH
                            );

                            detailImage.setIcon(new ImageIcon(scaled));
                            detailImage.setText("");
                        } else {
                            detailImage.setText("이미지 없음");
                        }
                    } else {
                        detailImage.setText("이미지 없음");
                    }
                } else {
                    detailImage.setText("사진 없음");
                }

                cardLayout.show(mainPanel, "detail");
            }
        });

        JLabel resultLabel = new JLabel("검색 결과 (0건)");

        JPanel resultPanel = new JPanel(new BorderLayout(5, 10));
        resultPanel.setOpaque(false);
        resultPanel.add(new JScrollPane(searchTable), BorderLayout.CENTER);
        resultPanel.add(resultLabel, BorderLayout.SOUTH);

        searchContentPanel.add(resultPanel, BorderLayout.CENTER);
        searchPanel.add(searchContentPanel, BorderLayout.CENTER);

        // 검색 기능
        Runnable searchAction = () -> {
            String keyword = searchField.getText().trim().toLowerCase();

            searchModel.setRowCount(0);

            if (keyword.isEmpty()) {
                resultLabel.setText("검색어를 입력해 주세요.");
                return;
            }

            int count = 0;

            try (BufferedReader reader =
                         new BufferedReader(new FileReader("lost_items.txt"))) {

                String line;

                while ((line = reader.readLine()) != null) {
                    if (line.trim().isEmpty()) {
                        continue;
                    }

                    String[] data = line.split("\\|", -1);

                    if (data.length < 5) {
                        continue;
                    }

                    String name = data[0];
                    String place = data[1];

                    if (name.toLowerCase().contains(keyword)
                            || place.toLowerCase().contains(keyword)) {

                        count++;

                        String status = data[4].isEmpty()
                                ? "보관 중" : data[4];

                        String description = data.length > 3 ? data[3] : "";
                        String imagePath = data.length > 6 ? data[6] : "";

                        searchModel.addRow(new Object[]{
                                count, name, place, data[2], status,
                                description, imagePath
                        });
                    }
                }

                resultLabel.setText("검색 결과 (" + count + "건)");

            } catch (Exception ex) {
                ex.printStackTrace();
                resultLabel.setText("파일을 읽는 중 오류가 발생했습니다.");
            }
        };

        searchingButton.addActionListener(e -> searchAction.run());
        searchField.addActionListener(e -> searchAction.run());


        // 오늘의 분실 예방 팁
        String[] tips = {
                "외출 전 소지품을 한 번 더 확인해 보세요!",
                "세탁실 이용 전 주머니를 확인해 보세요!",
                "공동구역에 물건을 두고 오지 않도록 주의하세요!",
                "소지품에 이름을 표시해 보세요!",
                "귀중품은 자리를 비울 때 꼭 챙겨 주세요!"
        };
        Random random = new Random();
        String todayTip = tips[random.nextInt(tips.length)];

        JLabel tipLabel = new JLabel(" 오늘의 팁  |  " + todayTip);
        tipLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 11));
        tipLabel.setForeground(new Color(120, 130, 145));
        tipLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        tipLabel.setBorder(
                BorderFactory.createEmptyBorder(18, 0, 0, 0)
        );
        panel.add(tipLabel);

        // 화상을 mainpanel에 추가
        mainPanel.add(panel, "menu");
        mainPanel.add(register, "register");
        mainPanel.add(listPanel, "list");
        mainPanel.add(detailPanel, "detail");
        mainPanel.add(searchPanel, "search");

        // mainpanel을 창에 추가
        frame.add(mainPanel);

        // 창 설정
        frame.setSize(500, 400);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }

    private static void loadLostItems(DefaultTableModel tableModel) {
        tableModel.setRowCount(0);
        filewitch.clear();
        java.io.File file = new java.io.File("lost_items.txt");
        if (!file.exists()) {
            return;
        }

        class ItemRecord {
            String line;
            int fileIndex;

            ItemRecord(String line, int fileIndex) {
                this.line = line;
                this.fileIndex = fileIndex;
            }
        }

        //상태별 목록 만들기
        java.util.List<ItemRecord> storageRecords = new java.util.ArrayList<>();
        java.util.List<ItemRecord> completedRecords = new java.util.ArrayList<>();
        java.util.List<String> allValidLines = new java.util.ArrayList<>();
        LocalDate now = LocalDate.now();
        boolean fileChanged = false;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int currentIndex = 0;

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] data = line.split("\\|", -1);

                if (data.length < 4 || data[0].trim().isEmpty()) {
                    currentIndex++;
                    continue;
                }

                String status = data.length >= 5 && !data[4].isEmpty()
                        ? data[4] : "보관 중";

                //수령완료 후 한달이 지났나?
                if (status.equals("수령 완료") && data.length >= 6 && !data[5].trim().isEmpty()) {
                    try {
                        LocalDate completedDate = LocalDate.parse(data[5].trim());
                        if (!completedDate.plusMonths(1).isAfter(now)) {
                            fileChanged = true;
                            currentIndex++;
                            continue;
                        }
                    } catch (Exception e) {

                    }
                }

                allValidLines.add(line);
                ItemRecord record = new ItemRecord(line, currentIndex);
                if (status.equals("수령 완료")) {
                    completedRecords.add(record);
                } else {
                    storageRecords.add(record);
                }
                currentIndex++;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        if (fileChanged) {
            try (FileWriter writer = new FileWriter(file)) {
                for (String l : allValidLines) {
                    writer.write(l + System.lineSeparator());
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        java.util.Collections.reverse(storageRecords);
        java.util.Collections.reverse(completedRecords);

        java.util.List<ItemRecord> displayRecords = new java.util.ArrayList<>();
        displayRecords.addAll(storageRecords);
        displayRecords.addAll(completedRecords);

        for (int i = 0; i < displayRecords.size(); i++) {
            ItemRecord rec = displayRecords.get(i);
            filewitch.add(rec.fileIndex);
            String[] data = rec.line.split("\\|", -1);
            String status = data.length >= 5 && !data[4].isEmpty() ? data[4] : "보관 중";
            tableModel.addRow(new Object[]{
                    i + 1, data[0], data[1], data[2], status, "보기"
            });
        }
    }

    // 테이블 행 번호에 해당하는 항목의 상태를 안전하게 변경(보관중<_>수령완료)
    private static boolean updateItemStatusByIndex(int modelRow, String newStatus) {
        if (modelRow < 0 || modelRow >= filewitch.size()) {
            return false;
        }

        int fileIndex = filewitch.get(modelRow);
        java.io.File file = new java.io.File("lost_items.txt");
        java.util.List<String> allLines = new java.util.ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                allLines.add(line);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }

        if (fileIndex < 0 || fileIndex >= allLines.size()) {
            return false;
        }

        boolean updated = false;
        for (int i = 0; i < allLines.size(); i++) {
            if (i == fileIndex) {
                String[] data = allLines.get(i).split("\\|", -1);
                if (data.length < 7) {
                    String[] newData = new String[7];
                    System.arraycopy(data, 0, newData, 0, data.length);
                    for (int k = data.length; k < 7; k++) newData[k] = "";
                    data = newData;
                }

                data[4] = newStatus;
                if (newStatus.equals("수령 완료")) {
                    data[5] = LocalDate.now().toString();
                } else {
                    data[5] = "";
                }
                allLines.set(i, String.join("|", data));
                updated = true;
                break;
            }
        }
        if (!updated) return false;

        try (FileWriter writer = new FileWriter(file)) {
            for (String l : allLines) {
                writer.write(l + System.lineSeparator());
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // 같은 이름이고 보관 중인 물건의 개수 확인
    private static int countDuplicateItems(String name) {
        int count = 0;
        java.io.File file = new java.io.File("lost_items.txt");
        if (!file.exists()) {
            return 0;
        }
        try (BufferedReader reader =
                     new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] data = line.split("\\|", -1);
                if (data.length < 5) {
                    continue;
                }
                String savedName = data[0].trim();
                String status = data[4].isEmpty()
                        ? "보관 중" : data[4];
                if (savedName.equalsIgnoreCase(name.trim())
                        && status.equals("보관 중")) {
                    count++;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return count;
    }
}