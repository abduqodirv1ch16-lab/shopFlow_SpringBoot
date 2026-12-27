package uz.pdp;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import uz.pdp.controller.FileUploadController;
import uz.pdp.controller.ProductController;
import uz.pdp.dto.request.CartItemRequest;
import uz.pdp.dto.request.PaymentRequest;
import uz.pdp.entity.*;
import uz.pdp.enums.PaymentStatus;
import uz.pdp.exception.BadRequestException;
import uz.pdp.exception.GlobalExceptionHandler;
import uz.pdp.mapper.CartMapper;
import uz.pdp.mapper.OrderMapper;
import uz.pdp.repo.*;
import uz.pdp.service.ProductService;
import uz.pdp.service.UserService;
import uz.pdp.service.impl.*;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static uz.pdp.enums.OrderStatus.*;

class ShopFlowRegressionTest {
    private final UserService users = mock(UserService.class);
    private final ProductRepo products = mock(ProductRepo.class);
    private final OrderRepo orders = mock(OrderRepo.class);
    private final PaymentRepo payments = mock(PaymentRepo.class);
    private final CartRepo carts = mock(CartRepo.class);
    private final OrderServiceImpl service = new OrderServiceImpl(users, carts, mock(AddressRepo.class),
            products, orders, mock(OrderMapper.class), mock(UserRepo.class), payments);
    private final User user = User.builder().id(1L).build();
    private final Order order = Order.builder().id(2L).user(user).build();

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void cancellationRestoresStockAndRefundsOnce(boolean admin) {
        order.setStatus(CONFIRMED);
        Product product = Product.builder().id(3L).quantity(7).build();
        OrderItem item = new OrderItem();
        item.setProduct(product);
        item.setQuantity(3);
        order.addItem(item);
        Payment payment = new Payment();
        payment.setPaymentStatus(PaymentStatus.SUCCESS);
        when(users.getCurrentAuthenticatedUser()).thenReturn(user);
        when(orders.findLockedById(2L)).thenReturn(Optional.of(order));
        when(orders.findByIdAndUserId(2L, 1L)).thenReturn(Optional.of(order));
        when(products.findLockedById(3L)).thenReturn(Optional.of(product));
        when(payments.findByOrderIdOrderByCreatedAtDesc(2L)).thenReturn(List.of(payment));

        if (admin) service.updateOrderStatus(2L, CANCELLED);
        else service.cancelMyOrder(2L);

        assertEquals(CANCELLED, order.getStatus());
        assertEquals(PaymentStatus.REFUNDED, payment.getPaymentStatus());
        assertThrows(BadRequestException.class, () -> service.cancelMyOrder(2L));
        assertEquals(10, product.getQuantity());
    }

    @Test
    void statusCannotSkipOrReverseDeliverySteps() {
        when(orders.findLockedById(2L)).thenReturn(Optional.of(order));
        assertThrows(BadRequestException.class, () -> service.updateOrderStatus(2L, DELIVERED));
        for (var next : List.of(CONFIRMED, PROCESSING, SHIPPED, DELIVERED)) {
            service.updateOrderStatus(2L, next);
            assertEquals(next, order.getStatus());
        }
        assertThrows(BadRequestException.class, () -> service.updateOrderStatus(2L, PENDING));
        assertThrows(BadRequestException.class, () -> service.updateOrderStatus(2L, CANCELLED));
    }

    @Test
    void successfulPaymentCannotBeRepeated() {
        when(users.getCurrentAuthenticatedUser()).thenReturn(user);
        when(orders.findLockedById(2L)).thenReturn(Optional.of(order));
        var processor = new PaymentServiceImpl(users, orders, payments);
        processor.processTestPayment(2L, new PaymentRequest());
        assertEquals(CONFIRMED, order.getStatus());
        assertThrows(BadRequestException.class, () -> processor.processTestPayment(2L, new PaymentRequest()));
        verify(payments).save(any(Payment.class));
    }

    @Test
    void cartQuantityCannotOverflow() {
        var items = mock(CartItemRepo.class);
        var cartService = new CartServiceImpl(users, carts, mock(CartMapper.class), products, items);
        when(users.getCurrentAuthenticatedUser()).thenReturn(user);
        when(carts.findByUserId(1L)).thenReturn(Optional.of(Cart.builder().id(4L).build()));
        when(products.findByIdAndActiveTrue(3L)).thenReturn(Optional.of(Product.builder().id(3L).quantity(10).build()));
        when(items.findByCartIdAndProductId(4L, 3L)).thenReturn(Optional.of(CartItems.builder().quantity(1).build()));
        CartItemRequest request = new CartItemRequest();
        request.setProductId(3L);
        request.setQuantity(Integer.MAX_VALUE);
        assertThrows(BadRequestException.class, () -> cartService.addItemToCart(request));
    }

    @ParameterizedTest
    @ValueSource(strings = {"?page=-1", "?size=0", "?size=101", "?sortBy=unknown", "?sortDir=x",
            "?minPrice=8&maxPrice=2", "/search", "/search?keyword=x&page=-1", "/abc"})
    void invalidProductRequestsReturn400(String path) throws Exception {
        var mvc = MockMvcBuilders.standaloneSetup(new ProductController(mock(ProductService.class)))
                .setControllerAdvice(new GlobalExceptionHandler()).build();
        mvc.perform(get("/api/v1/products" + path)).andExpect(status().isBadRequest());
    }

    @Test
    void invalidImageIsRejectedBeforeStorage() {
        var file = new MockMultipartFile("file", "test.jpg", "image/jpeg", new byte[]{1, 2, 3});
        assertThrows(BadRequestException.class, () -> new FileUploadController().uploadAvatar(file));
    }
}
