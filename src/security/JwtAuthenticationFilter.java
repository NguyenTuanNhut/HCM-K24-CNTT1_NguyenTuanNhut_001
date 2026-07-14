package security;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final String SECRET_KEY = "rikkei_secret_key_super_secure_do_not_share";
    private final HandlerExceptionResolver resolver;

    // Inject HandlerExceptionResolver để chuyển tiếp ngoại lệ lên tầng ControllerAdvice
    public JwtAuthenticationFilter(HandlerExceptionResolver resolver) {
        this.resolver = resolver;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
            
        String authHeader = request.getHeader("Authorization");
        
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
           
            try {
                String username = Jwts.parser()
                        .setSigningKey(SECRET_KEY)
                        .parseClaimsJws(token)
                        .getBody()
                        .getSubject();
                        
                if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    // Logic set Authentication vào SecurityContext (đã rút gọn)
                }
            } catch (ExpiredJwtException e) {
                // CHÌA KHÓA: Chuyển tiếp lỗi ExpiredJwtException lên HandlerExceptionResolver để xử lý tập trung
                resolver.resolveException(request, response, null, e);
                return; // Ngắt Chain tại đây để không đi tiếp vào các filter phía sau
            } catch (Exception e) {
                // Catch các lỗi liên quan đến token khác (SignatureException, MalformedJwtException...)
                resolver.resolveException(request, response, null, e);
                return;
            }
        }
        
        filterChain.doFilter(request, response);
    }
}
