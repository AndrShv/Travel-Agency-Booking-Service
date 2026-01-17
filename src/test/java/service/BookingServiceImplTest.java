package service;

import com.example.project.dto.BookingDto;
import com.example.project.entity.Booking;
import com.example.project.entity.TourCacheModel;
import com.example.project.entity.UserCacheModel;
import com.example.project.enums.BookingStatus;
import com.example.project.enums.HotelType;
import com.example.project.enums.TourType;
import com.example.project.enums.TransferType;
import com.example.project.event.AuthBookingResponseEvent;
import com.example.project.event.BookingAuthEvent;
import com.example.project.event.TourBookingCreatingEvent;
import com.example.project.event.TourBookingCreatingResponseEvent;
import com.example.project.exceptions.BookingNotFoundException;
import com.example.project.exceptions.TourNotFoundException;
import com.example.project.exceptions.UserNotFoundException;
import com.example.project.mappers.BookingMapper;
import com.example.project.repository.BookingRepository;
import com.example.project.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("BookingService Unit Tests")
class BookingServiceImplTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private UserCacheServiceImpl userCacheService;

    @Mock
    private BookingMapper bookingMapper;

    @Mock
    private TourCacheServiceImpl tourCacheService;

    @Mock
    private BookingToAuthProducer bookingToAuthProducer;

    @Mock
    private BookingToTourProducer bookingToTourProducer;

    @InjectMocks
    private BookingServiceImpl bookingService;

    private UUID bookingId;
    private UUID userId;
    private UUID tourId;
    private Booking booking;
    private BookingDto bookingDto;
    private UserCacheModel userCacheModel;
    private TourCacheModel tourCacheModel;

    @BeforeEach
    void setUp() {
        bookingId = UUID.randomUUID();
        userId = UUID.randomUUID();
        tourId = UUID.randomUUID();

        userCacheModel = new UserCacheModel();
        userCacheModel.setUserId(userId);
        userCacheModel.setUsername("testUser");
        userCacheModel.setEmail("test@example.com");

        tourCacheModel = new TourCacheModel();
        tourCacheModel.setTourId(tourId);
        tourCacheModel.setName("Paris Tour");
        tourCacheModel.setTourType(TourType.CULTURAL);
        tourCacheModel.setTransferType(TransferType.PLANE);
        tourCacheModel.setHotelType(HotelType.FOUR_STARS);
        tourCacheModel.setPrice(new BigDecimal("1500.00"));

        booking = new Booking();
        booking.setId(bookingId);
        booking.setUserId(userId);
        booking.setTourId(tourId);
        booking.setPeopleCount(2);
        booking.setBookingDate(LocalDate.now());
        booking.setStatus(BookingStatus.NEW);

        bookingDto = new BookingDto();
        bookingDto.setId(bookingId.toString());
        bookingDto.setUserId(userId.toString());
        bookingDto.setTourId(tourId.toString());
        bookingDto.setPeopleCount(2);
        bookingDto.setStatus(BookingStatus.NEW);
        bookingDto.setUserName("testUser");
        bookingDto.setTourName("Paris Tour");
    }

    // ==================== getAllBookings Tests ====================
    @Test
    @DisplayName("Should retrieve all bookings successfully")
    void testGetAllBookings_Success() {
        List<Booking> bookings = Arrays.asList(booking);

        lenient().when(bookingRepository.findAll()).thenReturn(bookings);
        lenient().when(bookingMapper.toDto(booking)).thenReturn(bookingDto);
        lenient().when(userCacheService.findById(userId)).thenReturn(Optional.of(userCacheModel));
        lenient().when(tourCacheService.findById(tourId)).thenReturn(Optional.of(tourCacheModel));

        List<BookingDto> result = bookingService.getAllBookings();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("testUser", result.get(0).getUserName());
        assertEquals("Paris Tour", result.get(0).getTourName());
        verify(bookingRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should return empty list when no bookings exist")
    void testGetAllBookings_Empty() {
        lenient().when(bookingRepository.findAll()).thenReturn(Arrays.asList());

        List<BookingDto> result = bookingService.getAllBookings();

        assertNotNull(result);
        assertEquals(0, result.size());
    }

    @Test
    @DisplayName("Should handle missing user and tour cache gracefully")
    void testGetAllBookings_MissingUserAndTour() {
        List<Booking> bookings = Arrays.asList(booking);

        lenient().when(bookingRepository.findAll()).thenReturn(bookings);
        lenient().when(bookingMapper.toDto(booking)).thenReturn(bookingDto);
        lenient().when(userCacheService.findById(userId)).thenReturn(Optional.empty());
        lenient().when(tourCacheService.findById(tourId)).thenReturn(Optional.empty());

        List<BookingDto> result = bookingService.getAllBookings();

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    // ==================== getBookingById Tests ====================
    @Test
    @DisplayName("Should retrieve booking by ID successfully")
    void testGetBookingById_Success() {
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));
        when(bookingMapper.toDto(booking)).thenReturn(bookingDto);

        BookingDto result = bookingService.getBookingById(bookingId);

        assertNotNull(result);
        assertEquals(bookingId.toString(), result.getId());
        verify(bookingRepository, times(1)).findById(bookingId);
    }

    @Test
    @DisplayName("Should throw BookingNotFoundException when booking not found")
    void testGetBookingById_NotFound() {
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.empty());

        assertThrows(BookingNotFoundException.class, () -> bookingService.getBookingById(bookingId));
    }

    // ==================== createBooking Tests ====================
    @Test
    @DisplayName("Should create booking successfully with existing user and tour")
    void testCreateBooking_Success() {
        BookingDto createDto = new BookingDto();
        createDto.setUserId(userId.toString());
        createDto.setTourId(tourId.toString());
        createDto.setPeopleCount(2);
        createDto.setStatus(BookingStatus.NEW);

        when(userCacheService.findById(userId)).thenReturn(Optional.of(userCacheModel));
        when(tourCacheService.findById(tourId)).thenReturn(Optional.of(tourCacheModel));
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);
        when(bookingMapper.toDto(booking)).thenReturn(bookingDto);

        BookingDto result = bookingService.createBooking(createDto);

        assertNotNull(result);
        assertEquals(userId.toString(), result.getUserId());
        assertEquals(tourId.toString(), result.getTourId());
        assertEquals("testUser", result.getUserName());
        assertEquals("Paris Tour", result.getTourName());
        verify(bookingRepository, times(1)).save(any(Booking.class));
    }

    @Test
    @DisplayName("Should create booking and fetch user from Auth service if not in cache")
    void testCreateBooking_UserNotInCache() {
        BookingDto createDto = new BookingDto();
        createDto.setUserId(userId.toString());
        createDto.setTourId(tourId.toString());
        createDto.setPeopleCount(2);
        createDto.setStatus(BookingStatus.NEW);

        AuthBookingResponseEvent authResponse = new AuthBookingResponseEvent();
        authResponse.setExists(true);
        authResponse.setUserId(userId);
        authResponse.setUsername("newUser");
        authResponse.setEmail("newuser@example.com");

        when(userCacheService.findById(userId)).thenReturn(Optional.empty());
        when(bookingToAuthProducer.checkUserInAuth(any(BookingAuthEvent.class))).thenReturn(authResponse);
        doNothing().when(userCacheService).save(any(UserCacheModel.class));
        when(tourCacheService.findById(tourId)).thenReturn(Optional.of(tourCacheModel));
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);
        when(bookingMapper.toDto(booking)).thenReturn(bookingDto);

        BookingDto result = bookingService.createBooking(createDto);

        assertNotNull(result);
        verify(bookingToAuthProducer, times(1)).checkUserInAuth(any(BookingAuthEvent.class));
        verify(userCacheService, times(1)).save(any(UserCacheModel.class));
    }

    @Test
    @DisplayName("Should throw UserNotFoundException when user doesn't exist in Auth service")
    void testCreateBooking_UserNotFound() {
        BookingDto createDto = new BookingDto();
        createDto.setUserId(userId.toString());
        createDto.setTourId(tourId.toString());
        createDto.setPeopleCount(2);
        createDto.setStatus(BookingStatus.NEW);

        AuthBookingResponseEvent authResponse = new AuthBookingResponseEvent();
        authResponse.setExists(false);

        when(userCacheService.findById(userId)).thenReturn(Optional.empty());
        when(bookingToAuthProducer.checkUserInAuth(any(BookingAuthEvent.class))).thenReturn(authResponse);

        assertThrows(UserNotFoundException.class, () -> bookingService.createBooking(createDto));
    }

    @Test
    @DisplayName("Should create booking and fetch tour from Tour service if not in cache")
    void testCreateBooking_TourNotInCache() {
        BookingDto createDto = new BookingDto();
        createDto.setUserId(userId.toString());
        createDto.setTourId(tourId.toString());
        createDto.setPeopleCount(2);
        createDto.setStatus(BookingStatus.NEW);

        TourBookingCreatingResponseEvent tourResponse = new TourBookingCreatingResponseEvent();
        tourResponse.setExists(true);
        tourResponse.setTourId(tourId);
        tourResponse.setName("New Paris Tour");
        tourResponse.setTourType(TourType.CULTURAL);
        tourResponse.setTransferType(TransferType.PLANE);
        tourResponse.setHotelType(HotelType.FOUR_STARS);
        tourResponse.setPrice(new BigDecimal("2000.00"));

        when(userCacheService.findById(userId)).thenReturn(Optional.of(userCacheModel));
        when(tourCacheService.findById(tourId)).thenReturn(Optional.empty());
        when(bookingToTourProducer.checkTourInTour(any(TourBookingCreatingEvent.class))).thenReturn(tourResponse);
        doNothing().when(tourCacheService).save(any(TourCacheModel.class));
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);
        when(bookingMapper.toDto(booking)).thenReturn(bookingDto);

        BookingDto result = bookingService.createBooking(createDto);

        assertNotNull(result);
        verify(bookingToTourProducer, times(1)).checkTourInTour(any(TourBookingCreatingEvent.class));
        verify(tourCacheService, times(1)).save(any(TourCacheModel.class));
    }

    @Test
    @DisplayName("Should throw TourNotFoundException when tour doesn't exist in Tour service")
    void testCreateBooking_TourNotFound() {
        BookingDto createDto = new BookingDto();
        createDto.setUserId(userId.toString());
        createDto.setTourId(tourId.toString());
        createDto.setPeopleCount(2);
        createDto.setStatus(BookingStatus.NEW);

        TourBookingCreatingResponseEvent tourResponse = new TourBookingCreatingResponseEvent();
        tourResponse.setExists(false);

        when(userCacheService.findById(userId)).thenReturn(Optional.of(userCacheModel));
        when(tourCacheService.findById(tourId)).thenReturn(Optional.empty());
        when(bookingToTourProducer.checkTourInTour(any(TourBookingCreatingEvent.class))).thenReturn(tourResponse);

        assertThrows(TourNotFoundException.class, () -> bookingService.createBooking(createDto));
    }

    // ==================== updateBookingStatus Tests ====================
    @Test
    @DisplayName("Should update booking status successfully")
    void testUpdateBookingStatus_Success() {
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(booking)).thenReturn(booking);

        bookingService.updateBookingStatus(bookingId, "CONFIRMED");

        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
        verify(bookingRepository, times(1)).save(booking);
    }

    @Test
    @DisplayName("Should throw BookingNotFoundException when updating status of non-existent booking")
    void testUpdateBookingStatus_NotFound() {
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.empty());

        assertThrows(BookingNotFoundException.class, () ->
                bookingService.updateBookingStatus(bookingId, "CONFIRMED"));
    }

    // ==================== updateBookingStatus (enum) Tests ====================
    @Test
    @DisplayName("Should update booking status with BookingStatus enum")
    void testUpdateBookingStatusEnum_Success() {
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(booking)).thenReturn(booking);
        when(bookingMapper.toDto(booking)).thenReturn(bookingDto);

        BookingDto result = bookingService.updateBookingStatus(bookingId, BookingStatus.CONFIRMED);

        assertNotNull(result);
        verify(bookingRepository, times(1)).save(booking);
    }

    // ==================== addTourToUserCart Tests ====================
    @Test
    @DisplayName("Should add tour to user cart successfully")
    void testAddTourToUserCart_Success() {
        when(userCacheService.findById(userId)).thenReturn(Optional.of(userCacheModel));
        when(tourCacheService.findById(tourId)).thenReturn(Optional.of(tourCacheModel));
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);

        bookingService.addTourToUserCart(userId, tourId, 3);

        ArgumentCaptor<Booking> bookingCaptor = ArgumentCaptor.forClass(Booking.class);
        verify(bookingRepository).save(bookingCaptor.capture());

        Booking savedBooking = bookingCaptor.getValue();
        assertEquals(userId, savedBooking.getUserId());
        assertEquals(tourId, savedBooking.getTourId());
        assertEquals(3, savedBooking.getPeopleCount());
    }

    @Test
    @DisplayName("Should fetch user from Auth service if not in cache when adding to cart")
    void testAddTourToUserCart_UserNotInCache() {
        AuthBookingResponseEvent authResponse = new AuthBookingResponseEvent();
        authResponse.setExists(true);
        authResponse.setUserId(userId);
        authResponse.setUsername("cartUser");
        authResponse.setEmail("cart@example.com");

        when(userCacheService.findById(userId)).thenReturn(Optional.empty());
        when(bookingToAuthProducer.checkUserInAuth(any(BookingAuthEvent.class))).thenReturn(authResponse);
        doNothing().when(userCacheService).save(any(UserCacheModel.class));
        when(tourCacheService.findById(tourId)).thenReturn(Optional.of(tourCacheModel));
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);

        bookingService.addTourToUserCart(userId, tourId, 2);

        verify(bookingToAuthProducer, times(1)).checkUserInAuth(any(BookingAuthEvent.class));
        verify(userCacheService, times(1)).save(any(UserCacheModel.class));
    }

    @Test
    @DisplayName("Should throw UserNotFoundException when user not found in Auth service during cart add")
    void testAddTourToUserCart_UserNotFound() {
        AuthBookingResponseEvent authResponse = new AuthBookingResponseEvent();
        authResponse.setExists(false);

        when(userCacheService.findById(userId)).thenReturn(Optional.empty());
        when(bookingToAuthProducer.checkUserInAuth(any(BookingAuthEvent.class))).thenReturn(authResponse);

        assertThrows(UserNotFoundException.class, () ->
                bookingService.addTourToUserCart(userId, tourId, 2));
    }

    @Test
    @DisplayName("Should throw TourNotFoundException when tour not found in cache during cart add")
    void testAddTourToUserCart_TourNotFound() {
        when(userCacheService.findById(userId)).thenReturn(Optional.of(userCacheModel));
        when(tourCacheService.findById(tourId)).thenReturn(Optional.empty());

        assertThrows(TourNotFoundException.class, () ->
                bookingService.addTourToUserCart(userId, tourId, 2));
    }

    // ==================== updateBooking Tests ====================
    @Test
    @DisplayName("Should update booking successfully")
    void testUpdateBooking_Success() {
        BookingDto updateDto = new BookingDto();
        updateDto.setUserId(userId.toString());
        updateDto.setTourId(tourId.toString());
        updateDto.setPeopleCount(5);
        updateDto.setStatus(BookingStatus.CONFIRMED);

        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);
        when(bookingMapper.toDto(booking)).thenReturn(bookingDto);

        BookingDto result = bookingService.updateBooking(bookingId, updateDto);

        assertNotNull(result);
        verify(bookingRepository, times(1)).save(any(Booking.class));
    }

    @Test
    @DisplayName("Should throw BookingNotFoundException when updating non-existent booking")
    void testUpdateBooking_NotFound() {
        BookingDto updateDto = new BookingDto();
        updateDto.setUserId(userId.toString());
        updateDto.setTourId(tourId.toString());

        when(bookingRepository.findById(bookingId)).thenReturn(Optional.empty());

        assertThrows(BookingNotFoundException.class, () ->
                bookingService.updateBooking(bookingId, updateDto));
    }

    // ==================== cancelBooking Tests ====================
    @Test
    @DisplayName("Should cancel booking successfully")
    void testCancelBooking_Success() {
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(booking)).thenReturn(booking);

        bookingService.cancelBooking(bookingId);

        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
        verify(bookingRepository, times(1)).save(booking);
    }

    // ==================== deleteBooking Tests ====================
    @Test
    @DisplayName("Should delete booking successfully")
    void testDeleteBooking_Success() {
        when(bookingRepository.existsById(bookingId)).thenReturn(true);

        bookingService.deleteBooking(bookingId);

        verify(bookingRepository, times(1)).deleteById(bookingId);
    }

    @Test
    @DisplayName("Should throw BookingNotFoundException when deleting non-existent booking")
    void testDeleteBooking_NotFound() {
        when(bookingRepository.existsById(bookingId)).thenReturn(false);

        assertThrows(BookingNotFoundException.class, () ->
                bookingService.deleteBooking(bookingId));
        verify(bookingRepository, never()).deleteById(any());
    }

    // ==================== getAllCustomBookings Tests ====================
    @Test
    @DisplayName("Should retrieve all custom bookings")
    void testGetAllCustomBookings_Success() {
        List<Booking> bookings = Arrays.asList(booking);

        lenient().when(bookingRepository.findAll()).thenReturn(bookings);
        lenient().when(bookingMapper.toDto(booking)).thenReturn(bookingDto);
        lenient().when(userCacheService.findById(userId)).thenReturn(Optional.of(userCacheModel));
        lenient().when(tourCacheService.findById(tourId)).thenReturn(Optional.of(tourCacheModel));

        List<BookingDto> result = bookingService.getAllCustomBookings();

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    // ==================== getCustomBookings Tests ====================
    @Test
    @DisplayName("Should retrieve custom bookings as entities")
    void testGetCustomBookings_Success() {
        List<Booking> bookings = Arrays.asList(booking);
        when(bookingRepository.findAll()).thenReturn(bookings);

        List<Booking> result = bookingService.getCustomBookings();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(bookingId, result.get(0).getId());
    }

    @Test
    @DisplayName("Should return empty list for custom bookings")
    void testGetCustomBookings_Empty() {
        when(bookingRepository.findAll()).thenReturn(Arrays.asList());

        List<Booking> result = bookingService.getCustomBookings();

        assertNotNull(result);
        assertEquals(0, result.size());
    }
}