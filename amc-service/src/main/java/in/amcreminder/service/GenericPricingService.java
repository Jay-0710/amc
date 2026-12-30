package in.amcreminder.service;

import in.amcreminder.model.entity.OrderItem;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class GenericPricingService {

    public static final int SCALE = 2;
    public static final RoundingMode ROUNDING = RoundingMode.HALF_UP;

    public BigDecimal calculateItemTotal(int quantity, BigDecimal unitPrice) {
        if (unitPrice == null) {
            return BigDecimal.ZERO.setScale(SCALE, ROUNDING);
        }
        return unitPrice.multiply(BigDecimal.valueOf(quantity)).setScale(SCALE, ROUNDING);
    }

    public BigDecimal calculateSubtotal(List<OrderItem> items) {
        if (items == null || items.isEmpty()) {
            return BigDecimal.ZERO.setScale(SCALE, ROUNDING);
        }
        BigDecimal sum = BigDecimal.ZERO;
        for (OrderItem item : items) {
            BigDecimal itemTotal = item.getTotalPrice() != null
                    ? item.getTotalPrice()
                    : calculateItemTotal(item.getQuantity(), item.getUnitPrice());
            sum = sum.add(itemTotal);
        }
        return sum.setScale(SCALE, ROUNDING);
    }

    public BigDecimal calculateTotalAmount(BigDecimal subtotal, BigDecimal discount, BigDecimal tax) {
        BigDecimal sub = subtotal != null ? subtotal : BigDecimal.ZERO;
        BigDecimal disc = discount != null ? discount : BigDecimal.ZERO;
        BigDecimal tx = tax != null ? tax : BigDecimal.ZERO;

        BigDecimal net = sub.subtract(disc).add(tx);
        return net.compareTo(BigDecimal.ZERO) < 0
                ? BigDecimal.ZERO.setScale(SCALE, ROUNDING)
                : net.setScale(SCALE, ROUNDING);
    }

    public BigDecimal calculatePendingAmount(BigDecimal totalAmount, BigDecimal paidAmount) {
        BigDecimal total = totalAmount != null ? totalAmount : BigDecimal.ZERO;
        BigDecimal paid = paidAmount != null ? paidAmount : BigDecimal.ZERO;

        BigDecimal pending = total.subtract(paid);
        return pending.compareTo(BigDecimal.ZERO) < 0
                ? BigDecimal.ZERO.setScale(SCALE, ROUNDING)
                : pending.setScale(SCALE, ROUNDING);
    }
}
