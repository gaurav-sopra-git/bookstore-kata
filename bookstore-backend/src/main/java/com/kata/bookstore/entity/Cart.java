package com.kata.bookstore.entity;

import java.util.ArrayList;
import java.util.List;

import com.kata.bookstore.exception.BusinessException;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "Carts")
public class Cart {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	
	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id", unique = true, nullable = false)
	private User user;
	
	@OneToMany(mappedBy = "cart" , orphanRemoval = true, cascade = CascadeType.ALL)
	private List<CartItem> items = new ArrayList<CartItem>();

	
	public static Cart createNewCart(User user) {
        if (user == null) {
            throw new BusinessException("A cart must belong to a user");
        }

        Cart cart = new Cart();
        cart.user = user;
        return cart;
    }

    public List<CartItem> getItems() {
        return List.copyOf(items);
    }

	public void addItem(Book book, int quantity) {
		if (book == null) {
			throw new BusinessException("Book must be present");
		}
		if (quantity <= 0) {
			throw new BusinessException("Quantity must be more than zero");
		}

		CartItem existingItem = items.stream().filter(item -> item.getBook().getId().equals(book.getId())).findFirst()
				.orElse(null);

		int quantityInCart = existingItem == null ? 0 : existingItem.getQuantity();
		ensureInStock(book, (long) quantityInCart + quantity);

		if (existingItem == null) {
			items.add(CartItem.createItem(quantity, book, this));
		} else {
			existingItem.increaseQuantity(quantity);
		}
	}

    public void removeItem(Long bookId) {
        CartItem item = findItem(bookId);
        items.remove(item);
    }

    public void updateItemQuantity(Long bookId, int quantity) {
        if (quantity <= 0) {
            throw new BusinessException("Quantity must be more than zero");
        }
        CartItem item = findItem(bookId);

        if (quantity > item.getQuantity()) {
            ensureInStock(item.getBook(), quantity);
        }
        item.updateQuantity(quantity);
    }

    public void clearItems() {
        items.clear();
    }
    
    private static void ensureInStock(Book book, long requestedQuantity) {
        int stock = book.getStock();
        if (requestedQuantity <= stock) {
            return;
        }
        if (stock <= 0) {
            throw new BusinessException("'" + book.getTitle() + "' is out of stock");
        }
        throw new BusinessException("Only " + stock + " in stock for '" + book.getTitle() + "'");
    }

    private CartItem findItem(Long bookId) {
        if (bookId == null) {
            throw new BusinessException("Book id must be present");
        }

        return items.stream()
                .filter(item -> item.getBook().getId().equals(bookId))
                .findFirst()
                .orElseThrow(() -> new BusinessException("Book is not present in the cart"));
    }
	
}
