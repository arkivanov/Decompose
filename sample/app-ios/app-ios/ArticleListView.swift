import SwiftUI

struct ArticleListView: View {
    private let component: any ArticleListComponent

    @StateValue
    private var model: ArticleListComponentModel

    init(_ component: any ArticleListComponent) {
        self.component = component
        _model = StateValue(component.models)
    }

    var body: some View {
        List(model.articles, id: \.id) { article in
            Text(article.title)
                .padding()
                .frame(maxWidth: .infinity, alignment: .leading)
                .onTapGesture { component.onArticleClicked(article: article) }
                .listRowBackground(
                    article.id == model.selectedArticleId ? Color.accentColor : Color.clear)
                .listRowInsets(EdgeInsets())
        }.listStyle(PlainListStyle())
    }
}

struct ArticleListView_Previews: PreviewProvider {
    static var previews: some View {
        ArticleListView(PreviewArticleListComponent(isToolbarVisible: false))
    }
}
