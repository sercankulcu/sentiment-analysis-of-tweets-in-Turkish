package SentimentAnalyzer;

/**
 * A small web server that classifies a Turkish tweet as positive or negative with five Weka
 * models (Naive Bayes, Multinomial Naive Bayes, Complement Naive Bayes, LibSVM and J48) and shows
 * their predictions and the majority vote.
 *
 *   java -cp "lib/*:bin" SentimentAnalyzer.SentimentAnalyzer [port]     (default port 11111)
 *
 * Run from the repository root, because the models are loaded from ./models.
 */

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Locale;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.eclipse.jetty.server.Request;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.handler.AbstractHandler;

import weka.classifiers.meta.FilteredClassifier;
import weka.core.Attribute;
import weka.core.FastVector;
import weka.core.Instance;
import weka.core.Instances;
import weka.core.SerializationHelper;

public class SentimentAnalyzer extends AbstractHandler {

	static final Locale TURKISH = new Locale("tr", "TR");
	static final String[] NAMES = { "Naive Bayes", "Multinomial Naive Bayes", "Complement Naive Bayes", "LibSVM", "J48" };
	static final String[] FILES = { "naivebayes", "multinomial", "complement", "libsvm", "j48" };

	private final FilteredClassifier[] models = new FilteredClassifier[FILES.length];

	SentimentAnalyzer() throws Exception {
		for (int i = 0; i < FILES.length; i++) {
			String file = "models/" + FILES[i] + ".model";
			try {
				models[i] = (FilteredClassifier) SerializationHelper.read(file);
			} catch (Exception e) {
				throw new IllegalStateException("Cannot load " + file + ". Run from the repository root with "
						+ "lib/weka.jar and lib/libsvm.jar on the class path.", e);
			}
			System.out.println("Loaded " + file);
		}
	}

	/** A one-instance data set in the layout the models were trained on. */
	static Instances makeInstance(String tweet) {
		String text = tweet.toLowerCase(TURKISH).replaceAll("[^a-zçğıöşü ]", " ");

		FastVector classValues = new FastVector(2);
		classValues.addElement("Negative");
		classValues.addElement("Positive");
		Attribute textAttribute = new Attribute("text", (FastVector) null);
		Attribute classAttribute = new Attribute("class", classValues);
		FastVector attributes = new FastVector(2);
		attributes.addElement(textAttribute);
		attributes.addElement(classAttribute);

		Instances instances = new Instances("Test relation", attributes, 1);
		instances.setClassIndex(1);
		Instance instance = new Instance(2);
		instance.setValue(textAttribute, text);
		instances.add(instance);
		return instances;
	}

	static String escape(String s) {
		StringBuilder b = new StringBuilder(s.length());
		for (char c : s.toCharArray()) {
			switch (c) {
				case '<': b.append("&lt;"); break;
				case '>': b.append("&gt;"); break;
				case '&': b.append("&amp;"); break;
				case '"': b.append("&quot;"); break;
				case '\'': b.append("&#39;"); break;
				default: b.append(c);
			}
		}
		return b.toString();
	}

	@Override
	public void handle(String target, Request baseRequest, HttpServletRequest request, HttpServletResponse response)
			throws IOException, ServletException {
		if (!"/".equals(target) && !"/analysis".equals(target)) {
			return;                                     // let Jetty answer 404 (e.g. /favicon.ico)
		}
		request.setCharacterEncoding("UTF-8");
		response.setContentType("text/html;charset=utf-8");
		response.setStatus(HttpServletResponse.SC_OK);
		baseRequest.setHandled(true);

		String tweet = request.getParameter("text");
		if (tweet != null) {
			tweet = tweet.trim();
		}
		PrintWriter out = response.getWriter();
		out.println("<!DOCTYPE html><html lang=\"en\"><head><meta charset=\"utf-8\">"
				+ "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">"
				+ "<title>Sentiment Analysis of Turkish Tweets</title><style>"
				+ "body{font-family:system-ui,sans-serif;max-width:720px;margin:40px auto;padding:0 16px;color:#222}"
				+ "textarea{width:100%;font:inherit;padding:8px;box-sizing:border-box}"
				+ "button{margin-top:8px;padding:8px 18px;font:inherit;cursor:pointer}"
				+ "table{border-collapse:collapse;margin-top:16px;min-width:340px}"
				+ "td,th{border-bottom:1px solid #ddd;padding:6px 10px;text-align:left}"
				+ ".Positive{color:#1a7f37;font-weight:600}.Negative{color:#c62828;font-weight:600}"
				+ "</style></head><body>");
		out.println("<h1>Sentiment Analysis of Turkish Tweets</h1>");
		out.println("<form method=\"post\" action=\"/analysis\" accept-charset=\"UTF-8\">"
				+ "<textarea name=\"text\" rows=\"3\" maxlength=\"280\" placeholder=\"Bir tweet yazın / Enter a tweet\">"
				+ (tweet == null ? "" : escape(tweet)) + "</textarea><br>"
				+ "<button type=\"submit\">Analyze</button></form>");

		if (tweet != null && !tweet.isEmpty()) {
			Instances instances = makeInstance(tweet);
			out.println("<table><tr><th>Model</th><th>Prediction</th></tr>");
			int positive = 0;
			for (int i = 0; i < models.length; i++) {
				String label;
				try {
					double pred = models[i].classifyInstance(instances.instance(0));
					label = instances.classAttribute().value((int) pred);
				} catch (Exception e) {
					label = "error";
				}
				if ("Positive".equals(label)) {
					positive++;
				}
				out.println("<tr><td>" + NAMES[i] + "</td><td class=\"" + label + "\">" + label + "</td></tr>");
			}
			String vote = positive * 2 > models.length ? "Positive" : "Negative";
			out.println("<tr><th>Majority vote</th><th class=\"" + vote + "\">" + vote + " (" + positive + " of "
					+ models.length + " positive)</th></tr></table>");
		}
		out.println("</body></html>");
	}

	public static void main(String[] args) throws Exception {
		int port = args.length > 0 ? Integer.parseInt(args[0]) : 11111;
		Server server = new Server(port);
		server.setHandler(new SentimentAnalyzer());
		server.start();
		System.out.println("Open http://localhost:" + port + "/ in a browser.");
		server.join();
	}
}
