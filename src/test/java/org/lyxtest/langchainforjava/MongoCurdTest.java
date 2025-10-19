package org.lyxtest.langchainforjava;

import org.junit.jupiter.api.Test;
import org.lyxtest.langchainforjava.bean.ChatMessages;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

@SpringBootTest
public class MongoCurdTest {

    @Autowired
    private MongoTemplate mongoTemplate;


    public static final String COLLECTION_NAME = "chat_messages";
//    @Test
//    public void testInsert(){
//     ChatMessages chatMessages = new ChatMessages();
//     chatMessages.setContent("hello world");

//     ChatMessages saved = mongoTemplate.insert(chatMessages);

//     assertThat(saved).isNotNull();
//     assertThat(saved.getId()).isNotNull(); // 假设有id字段
//     assertThat(saved.getContent()).isEqualTo("hello world");

//     // 可选：查询数据库确认
//     ChatMessages found = mongoTemplate.findById(saved.getId(), ChatMessages.class);
//     assertThat(found).isNotNull();
//     assertThat(found.getContent()).isEqualTo("hello world");
//    }

//    //随机插入十条聊天问答记录
//    @Test
//    public void insertRandomChatMessages() {
//        Random random = new Random();
//        for (int i = 0; i < 10; i++) {
//            ChatMessages chatMessages = new ChatMessages();
//            // 随机内容，可以用UUID或随机数
//            chatMessages.setContent("msg-" + UUID.randomUUID() + "-" + random.nextInt(10000));
//            // 如有其他字段可继续设置
//            mongoTemplate.insert(chatMessages);
//        }
//        System.out.println("插入10条随机数据完成！");
//    }

    @Test
    public void testFind(){
        Criteria criteria = Criteria.where("Id").is("6859599edbd86f5d49095dab");
        Query query = new Query(criteria);
        ChatMessages chatMessages = mongoTemplate.findOne(query, ChatMessages.class);
        System.out.println(COLLECTION_NAME+chatMessages.getContent());
    }

}