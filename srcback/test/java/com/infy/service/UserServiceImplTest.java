package com.infy.service;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import com.infy.grocerysync.dto.TagDTO;
import com.infy.grocerysync.dto.UserDTO;
import com.infy.grocerysync.entity.Tag;
import com.infy.grocerysync.entity.User;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.repository.TagRepository;
import com.infy.grocerysync.repository.UserRepository;
import com.infy.grocerysync.service.UserServiceImpl;
@ExtendWith(MockitoExtension.class)
public class UserServiceImplTest {
    @Mock
    private UserRepository userRepo;
    @Mock
    private TagRepository tagRepo;
    @InjectMocks
    private UserServiceImpl userService;
    private User user;
    private Tag tag;
    @BeforeEach
    void setUp() {
       // MockitoAnnotations.openMocks(this);
        user = new User();
        user.setId(1);
        user.setName("Maniesh");
        user.setTags(new ArrayList<>());
        tag = new Tag();
        tag.setId(10);
        tag.setName("Groceries");
        tag.setCreatedAt(LocalDateTime.now());
    }
    @Test
    void getProfileSuccessTest() throws GroceryException {
        user.getTags().add(tag);
        when(userRepo.findById(1))
                .thenReturn(Optional.of(user));
        UserDTO dto = userService.getProfile(1);
        assertNotNull(dto);
        assertEquals("Maniesh", dto.getName());
        assertEquals(1, dto.getTags().size());
    }
    @Test
    void getProfileEmptyTagsTest() throws GroceryException {
        when(userRepo.findById(1))
                .thenReturn(Optional.of(user));
        UserDTO dto = userService.getProfile(1);
        assertNotNull(dto);
        assertTrue(dto.getTags().isEmpty());
    }
    @Test
    void getProfileUserNotFoundTest() {
        when(userRepo.findById(1))
                .thenReturn(Optional.empty());
        GroceryException ex = assertThrows(
                GroceryException.class,
                () -> userService.getProfile(1)
        );
        assertEquals(
                "SERVICE.USER.NOT_FOUND",
                ex.getMessage()
        );
    }
    @Test
    void addTagExistingTagSuccessTest() throws GroceryException {
        when(userRepo.findById(1))
                .thenReturn(Optional.of(user));
        when(tagRepo.findByNameIgnoreCase("Groceries"))
                .thenReturn(Optional.of(tag));
        TagDTO dto = userService.addTag(1, "Groceries");
        assertNotNull(dto);
        assertEquals("Groceries", dto.getName());
        verify(userRepo, times(1))
                .save(user);
    }
    @Test
    void addTagNewTagSuccessTest() throws GroceryException {
        when(userRepo.findById(1))
                .thenReturn(Optional.of(user));
        when(tagRepo.findByNameIgnoreCase("Groceries"))
                .thenReturn(Optional.empty());
        when(tagRepo.save(any(Tag.class)))
                .thenReturn(tag);
        TagDTO dto = userService.addTag(1, "Groceries");
        assertNotNull(dto);
        verify(tagRepo, times(1))
                .save(any(Tag.class));
        verify(userRepo, times(1))
                .save(user);
    }
    @Test
    void addTagUserNotFoundTest() {
        when(userRepo.findById(1))
                .thenReturn(Optional.empty());
        GroceryException ex = assertThrows(
                GroceryException.class,
                () -> userService.addTag(1, "Groceries")
        );
        assertEquals(
                "SERVICE.USER.NOT_FOUND",
                ex.getMessage()
        );
    }
    @Test
    void addTagDuplicateTagNotAddedTest() throws GroceryException {
        user.getTags().add(tag);
        when(userRepo.findById(1))
                .thenReturn(Optional.of(user));
        when(tagRepo.findByNameIgnoreCase("Groceries"))
                .thenReturn(Optional.of(tag));
        TagDTO dto = userService.addTag(1, "Groceries");
        assertNotNull(dto);
        assertEquals(
                1,
                user.getTags().size()
        );
    }
    @Test
    void addTagTrimmedNameTest() throws GroceryException {
        when(userRepo.findById(1))
                .thenReturn(Optional.of(user));
        when(tagRepo.findByNameIgnoreCase("Groceries"))
                .thenReturn(Optional.of(tag));
        TagDTO dto =
                userService.addTag(1, "  Groceries  ");
        assertNotNull(dto);
    }
    @Test
    void addTagWhenTagsInitiallyNullOrEmptyTest() throws GroceryException {
        user.setTags(new ArrayList<>());
        when(userRepo.findById(1))
                .thenReturn(Optional.of(user));
        when(tagRepo.findByNameIgnoreCase("Groceries"))
                .thenReturn(Optional.of(tag));
        TagDTO dto =
                userService.addTag(1, "Groceries");
        assertNotNull(dto);
        assertFalse(user.getTags().isEmpty());
    }
    @Test
    void getAllTagsSuccessTest() {
        List<Tag> tags = List.of(tag);
        when(tagRepo.findAll())
                .thenReturn(tags);
        List<TagDTO> result =
                userService.getAllTags();
        assertFalse(result.isEmpty());
        assertEquals(
                "Groceries",
                result.get(0).getName()
        );
    }
    @Test
    void getAllTagsEmptyTest() {
        when(tagRepo.findAll())
                .thenReturn(new ArrayList<>());
        List<TagDTO> result =
                userService.getAllTags();
        assertTrue(result.isEmpty());
    }
    @Test
    void getAllTagsMultipleTagsTest() {
        Tag tag2 = new Tag();
        tag2.setId(2);
        tag2.setName("Vegetables");
        when(tagRepo.findAll())
                .thenReturn(List.of(tag, tag2));
        List<TagDTO> result =
                userService.getAllTags();
        assertEquals(2, result.size());
    }
}