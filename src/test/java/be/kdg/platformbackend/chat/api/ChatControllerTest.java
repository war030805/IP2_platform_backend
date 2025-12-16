package be.kdg.platformbackend.chat.api;

import be.kdg.platformbackend.TestHelper;
import be.kdg.platformbackend.friends.domain.Friendship;
import be.kdg.platformbackend.friends.domain.id.FriendshipId;
import be.kdg.platformbackend.user.domain.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;


@SpringBootTest
@AutoConfigureMockMvc
class ChatControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TestHelper testHelper;


    private void shouldCreateMessage() {
        User user1= testHelper.createRandomUser();
        var user2= testHelper.createRandomUser();

        Friendship friendship= testHelper.createFriendship(user1, user2);
    }
}