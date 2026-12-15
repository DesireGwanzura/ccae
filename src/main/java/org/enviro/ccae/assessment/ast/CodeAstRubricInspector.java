package org.enviro.ccae.assessment.ast;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.expr.NameExpr;
import com.github.javaparser.ast.stmt.*;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
public class CodeAstRubricInspector {

    private static final Set<String> BLOCKED_CLASSES = Set.of(
            "System", "Runtime", "ProcessBuilder", "Thread", "Class", "Method", "Field", "File", "Socket"
    );

    private static final Set<String> BLOCKED_METHODS = Set.of(
            "exit", "exec", "halt", "forName", "getDeclaredMethod", "loadLibrary"
    );

    public AstAnalysisResult inspectCode(String sourceCode) {
        List<String> securityViolations = new ArrayList<>();
        int emptyCatchCount = 0;
        int broadCatchCount = 0;
        int maxNestingDepth = 0;

        try {
            CompilationUnit cu = StaticJavaParser.parse(sourceCode);

            // 1. Security Check: Prohibited Class References
            cu.findAll(NameExpr.class).forEach(name -> {
                if (BLOCKED_CLASSES.contains(name.getNameAsString())) {
                    securityViolations.add("Prohibited class reference: " + name.getNameAsString());
                }
            });

            // 2. Security Check: Forbidden Method Calls
            cu.findAll(MethodCallExpr.class).forEach(method -> {
                if (BLOCKED_METHODS.contains(method.getNameAsString())) {
                    securityViolations.add("Forbidden method invocation: " + method.getNameAsString() + "()");
                }
            });

            // 3. Exception Quality Check: Catch Block Analysis
            for (CatchClause catchClause : cu.findAll(CatchClause.class)) {
                if (catchClause.getBody().isEmpty() || catchClause.getBody().getStatements().isEmpty()) {
                    emptyCatchCount++;
                }
                String caughtType = catchClause.getParameter().getType().asString();
                if ("Exception".equals(caughtType) || "Throwable".equals(caughtType)) {
                    broadCatchCount++;
                }
            }

            // 4. Code Structure: Maximum Nesting Depth
            maxNestingDepth = calculateMaxNesting(cu);

        } catch (Exception e) {
            securityViolations.add("Syntax parsing error: " + e.getMessage());
        }

        return new AstAnalysisResult(
                securityViolations.isEmpty(),
                securityViolations,
                emptyCatchCount,
                broadCatchCount,
                maxNestingDepth
        );
    }

    private int calculateMaxNesting(CompilationUnit cu) {
        int maxDepth = 0;
        for (Statement stmt : cu.findAll(Statement.class)) {
            if (stmt instanceof IfStmt || stmt instanceof ForStmt || stmt instanceof WhileStmt || stmt instanceof DoStmt) {
                int depth = 1;
                var current = stmt.getParentNode();
                while (current.isPresent()) {
                    var node = current.get();
                    if (node instanceof IfStmt || node instanceof ForStmt || node instanceof WhileStmt || node instanceof DoStmt) {
                        depth++;
                    }
                    current = node.getParentNode();
                }
                maxDepth = Math.max(maxDepth, depth);
            }
        }
        return maxDepth;
    }

    public record AstAnalysisResult(
            boolean isSecure,
            List<String> securityViolations,
            int emptyCatchCount,
            int broadCatchCount,
            int maxNestingDepth
    ) {}
}
