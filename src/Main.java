import javax.swing.*;
import java.awt.*;
import java.awt.Dimension;
import javax.swing.text.MaskFormatter;
import java.io.FileWriter;
import java.io.FileReader;
import java.io.BufferedReader;
import javax.swing.table.DefaultTableModel;

class LostItem{
    String name;
    String place;
    String date;
    String description;
    String status;
}

public class Main {
    static JFormattedTextField date;

    public static void main(String[] args) {
        JFrame frame = new JFrame("Find-Dorm");

        //첫번째 화면(menu)
        JPanel panel=new JPanel();
        panel.setLayout(new BoxLayout(panel,BoxLayout.Y_AXIS));

        //화면전환
        CardLayout cardLayout = new CardLayout();
        JPanel mainPanel = new JPanel(cardLayout);

        //분실물 등록 버튼
        JButton button= new JButton("분실물 등록");
        button.addActionListener(e -> {
            cardLayout.show(mainPanel,"register");
        });
        button.setAlignmentX(0.5f);
        panel.add(button);

        //분실물 검색 버튼
        JButton search=new JButton("분실물 검색");
        search.addActionListener(e ->{} );
        search.setAlignmentX(0.5f);
        panel.add(search);

        //분실물 등록화면
        JPanel register = new JPanel();
        register.setLayout(new BoxLayout(register,BoxLayout.Y_AXIS));
        JLabel title = new JLabel("분실물 등록");
        register.add(title);

        JPanel namePanel = new JPanel();
        namePanel.setMaximumSize(new Dimension(400,40));
        namePanel.setAlignmentX(0.5f);
        JLabel itemname=new JLabel("물건 이름");
        namePanel.add(itemname);
        JTextField itemname1 = new JTextField();
        namePanel.add(itemname1);
        register.add(namePanel);
        itemname1.setPreferredSize(new Dimension(200,30));

        JPanel placePanel=new JPanel();
        placePanel.setMaximumSize(new Dimension(400,40));
        placePanel.setAlignmentX(0.5f);
        JLabel itemplace=new JLabel("발견 장소");
        placePanel.setAlignmentX(0.5f);
        placePanel.add(itemplace);
        JTextField itemplace1=new JTextField();
        placePanel.add(itemplace1);
        register.add(placePanel);
        itemplace1.setPreferredSize(new Dimension(200,30));

        JPanel datePanel = new JPanel();
        datePanel.setMaximumSize(new Dimension(400,40));
        datePanel.setAlignmentX(0.5f);
        JLabel dateLabel=new JLabel("발견 날짜");
        datePanel.add(dateLabel);

        try {
            MaskFormatter dateFormat = new MaskFormatter("####-##-##");
            date = new JFormattedTextField(dateFormat);
            date.setPreferredSize(new Dimension(200, 30));
            datePanel.add(date);
        } catch (Exception e) {
            e.printStackTrace(); // 만약에 오류가 나면 오류내용을 자세히 보여줌
        }
        register.add(datePanel);

        JPanel describePanel = new JPanel();
        JLabel describeLabel = new JLabel("상세 설명");
        describePanel.setAlignmentX(0.5f);
        describePanel.add(describeLabel);
        JTextArea describe = new JTextArea();
        describe.setPreferredSize(new Dimension(300,100));
        describePanel.add(describe);
        register.add(describePanel);

        //분실물 목록 화면
        JPanel listPanel=new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel,BoxLayout.Y_AXIS));

        JLabel listTitle=new JLabel("분실물 목록");
        listPanel.add(listTitle);

        // 1. 표의 열(컬럼) 이름 설정
        String[] columnNames = {"번호", "물건 이름", "발견 장소", "발견 날짜", "상태", "상세보기"};

        // 2. 데이터를 관리할 모델 생성 및 JTable에 연결
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0);
        JTable table = new JTable(tableModel);

        // 3. JScrollPane에 테이블을 넣어 열 제목과 스크롤바가 보이도록 설정
        JScrollPane scrollPane = new JScrollPane(table);
        listPanel.add(scrollPane);

        //분실물 목록 버튼
        JButton list = new JButton("분실물 목록");
        list.addActionListener(e -> {
            cardLayout.show(mainPanel, "list");

            try {
                BufferedReader reader = new BufferedReader(new FileReader("lost_items.txt"));
                String line;

                tableModel.setRowCount(0); // 목록 화면을 열 때 표의 기존 데이터를 모두 비움

                while ((line = reader.readLine()) != null) {
                    String[] data = line.split("\\|");

                    // 기존 데이터에 상태 값이 없을 경우를 대비한 호환성 처리
                    String status = "보관 중";
                    if (data.length > 4) {
                        status = data[4];
                    }

                    // 현재 표의 행 개수를 가져와 임시 번호로 사용
                    int num = tableModel.getRowCount() + 1;

                    // 표에 새로운 행 추가 (번호, 이름, 장소, 날짜, 상태, 상세보기 텍스트)
                    tableModel.addRow(new Object[]{num, data[0], data[1], data[2], status, "보기"});
                }
                reader.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
        list.setAlignmentX(0.5f);
        panel.add(list);


        //화면들을 mainpanel에 넣기
        mainPanel.add(panel,"menu");
        mainPanel.add(register, "register");
        mainPanel.add(listPanel,"list");

        //mainpanel을 창에 넣기
        frame.add(mainPanel);

        //창설정
        frame.setSize(500, 400);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }
}